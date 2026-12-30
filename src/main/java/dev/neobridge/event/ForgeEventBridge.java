package dev.neobridge.event;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.extensions.IBlockExtension;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingHurtEvent;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSleepInBedEvent;
import net.neoforged.neoforge.event.entity.player.SleepingTimeCheckEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;

/** Pergunta aos mods, nas duas APIs, o que o jogo vai fazer. Quem chama sao os mixins; sem ouvintes nada muda. */
public final class ForgeEventBridge {
   private ForgeEventBridge() {
   }

   public static BridgeEventBus bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   /** Uma plantacao vai crescer? {@code grows} e o que o jogo decidiu. */
   public static boolean cropGrows(Level level, BlockPos pos, BlockState state, boolean grows) {
      BridgeEventBus bus = bus();
      if (bus.hasListeners(CropGrowEvent.Pre.class)) {
         grows = switch (bus.post(new CropGrowEvent.Pre(level, pos, state)).getResult()) {
            case GROW -> true;
            case DO_NOT_GROW -> false;
            case DEFAULT -> grows;
         };
      }

      if (bus.hasListeners(BlockEvent.CropGrowEvent.Pre.class)) {
         grows = answer(bus.post(new BlockEvent.CropGrowEvent.Pre(level, pos, state)), grows);
      }

      return grows;
   }

   public static void cropGrew(Level level, BlockPos pos, BlockState before) {
      BridgeEventBus bus = bus();
      boolean neo = bus.hasListeners(CropGrowEvent.Post.class);
      boolean forge = bus.hasListeners(BlockEvent.CropGrowEvent.Post.class);
      if (neo || forge) {
         BlockState now = level.getBlockState(pos);
         if (now != before) {
            if (neo) {
               bus.post(new CropGrowEvent.Post(level, pos, before, now));
            }

            if (forge) {
               bus.post(new BlockEvent.CropGrowEvent.Post(level, pos, before, now));
            }
         }
      }
   }

   private static boolean answer(Event event, boolean byDefault) {
      return switch (event.neobridge$result) {
         case ALLOW -> true;
         case DENY -> false;
         case DEFAULT -> byDefault;
      };
   }

   /** Forge: uma recusa logo a partida, ou null para o jogo decidir. */
   public static Player.BedSleepingProblem sleepInBed(Player player, Optional<BlockPos> pos) {
      BridgeEventBus bus = bus();
      return bus.hasListeners(PlayerSleepInBedEvent.class) ? bus.post(new PlayerSleepInBedEvent(player, pos)).getResultStatus() : null;
   }

   /** NeoForge: o jogo ja decidiu ({@code problem}, ou null se pode dormir) e o mod pode trocar a resposta. */
   public static Player.BedSleepingProblem canSleep(ServerPlayer player, BlockPos pos, Player.BedSleepingProblem problem) {
      BridgeEventBus bus = bus();
      return bus.hasListeners(CanPlayerSleepEvent.class) ? bus.post(new CanPlayerSleepEvent(player, pos, problem)).getProblem() : problem;
   }

   /** Forge: sao horas de dormir? */
   public static boolean sleepingTime(Player player, Optional<BlockPos> pos, boolean night) {
      BridgeEventBus bus = bus();
      return bus.hasListeners(SleepingTimeCheckEvent.class) ? answer(bus.post(new SleepingTimeCheckEvent(player, pos)), night) : night;
   }

   /** NeoForge: quem ja dorme continua a dormir? */
   public static boolean continueSleeping(LivingEntity entity, boolean allowed) {
      BridgeEventBus bus = bus();
      return bus.hasListeners(CanContinueSleepingEvent.class)
         ? bus.post(new CanContinueSleepingEvent(entity, allowed ? null : Player.BedSleepingProblem.NOT_POSSIBLE_NOW)).mayContinueSleeping()
         : allowed;
   }

   /** Forge: o dano antes da armadura. Negativo quer dizer recusado. */
   public static float hurt(LivingEntity entity, net.minecraft.world.damagesource.DamageSource source, float amount) {
      BridgeEventBus bus = bus();
      if (!bus.hasListeners(LivingHurtEvent.class)) {
         return amount;
      }

      LivingHurtEvent event = bus.post(new LivingHurtEvent(entity, source, amount));
      return event.isCanceled() ? -1.0F : event.getAmount();
   }

   public static TriState tri(Event.Result result) {
      return switch (result) {
         case ALLOW -> TriState.TRUE;
         case DENY -> TriState.FALSE;
         case DEFAULT -> TriState.DEFAULT;
      };
   }

   /** O bloco em que esta ferramenta torna este: null se um mod recusou, o mesmo se ninguem disse nada e o jogo decide. */
   public static BlockState toolChange(BlockState state, UseOnContext context, ItemAbility ability) {
      BlockState changed = EventHooks.onToolUse(state, context, ability, false);
      if (changed == state && dev.neobridge.compat.Overrides.has(state.getBlock(), "getToolModifiedState")) {
         BlockState own = ((IBlockExtension)state.getBlock()).getToolModifiedState(state, context, ability, false);
         return own == null ? state : own;
      }

      return changed;
   }

   /** O mesmo ja feito no mundo. Null quer dizer que o jogo deve seguir como sempre. */
   public static InteractionResult useTool(UseOnContext context, ItemAbility ability, SoundEvent sound) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BlockState state = level.getBlockState(pos);
      BlockState changed = toolChange(state, context, ability);
      if (changed == null) {
         return InteractionResult.PASS;
      }

      if (changed == state) {
         return null;
      }

      Player player = context.getPlayer();
      level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
      if (!level.isClientSide) {
         level.setBlock(pos, changed, 11);
         level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, changed));
         if (player != null) {
            context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
         }
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}
