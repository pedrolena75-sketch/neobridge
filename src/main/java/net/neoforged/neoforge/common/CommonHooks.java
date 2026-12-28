package net.neoforged.neoforge.common;

import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

// Parcial: os ganchos que mods chamam diretamente.
public final class CommonHooks {
   private static final ThreadLocal<Player> CRAFTING_PLAYER = new ThreadLocal<>();

   private CommonHooks() {
   }

   public static net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent onDamageBlock(
      LivingEntity blocker, net.neoforged.neoforge.common.damagesource.DamageContainer container, boolean originalBlocked
   ) {
      net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent event = new net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent(
         blocker, container, originalBlocked
      );
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
      return event;
   }

   public static void setCraftingPlayer(Player player) {
      CRAFTING_PLAYER.set(player);
   }

   public static Player getCraftingPlayer() {
      return CRAFTING_PLAYER.get();
   }

   public static boolean canEntityDestroy(Level level, BlockPos pos, LivingEntity entity) {
      BlockState state = level.getBlockState(pos);
      return net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, entity)
         && ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)state).canEntityDestroy(level, pos, entity);
   }

   public static InteractionResult onInteractEntity(Player player, Entity entity, InteractionHand hand) {
      PlayerInteractEvent.EntityInteract event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player, hand, entity));
      return event.isCanceled() ? event.getCancellationResult() : null;
   }

   public static boolean onPlayerAttackTarget(Player player, Entity target) {
      return !NeoForge.EVENT_BUS.post(new AttackEntityEvent(player, target)).isCanceled();
   }

   public static net.neoforged.neoforge.event.level.BlockEvent.BreakEvent fireBlockBreak(
      Level level, net.minecraft.world.level.GameType gameType, net.minecraft.server.level.ServerPlayer player, BlockPos pos, BlockState state
   ) {
      net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event = new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, state, player);
      // como no NeoForge: modo aventura/espectador ou item que nao pode partir ja chegam cancelados
      if (gameType.isBlockPlacingRestricted() && player.blockActionRestricted(level, pos, gameType)
         || !player.getMainHandItem().getItem().canAttackBlock(state, level, pos, player)) {
         event.setCanceled(true);
      }

      return NeoForge.EVENT_BUS.post(event);
   }

   public static PlayerInteractEvent.LeftClickBlock onLeftClickBlock(
      Player player, BlockPos pos, net.minecraft.core.Direction face, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action action
   ) {
      PlayerInteractEvent.LeftClickBlock.Action converted = switch (action) {
         case STOP_DESTROY_BLOCK -> PlayerInteractEvent.LeftClickBlock.Action.STOP;
         case ABORT_DESTROY_BLOCK -> PlayerInteractEvent.LeftClickBlock.Action.ABORT;
         default -> PlayerInteractEvent.LeftClickBlock.Action.START;
      };
      return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face, converted));
   }

   public static PlayerInteractEvent.LeftClickBlock onClientMineHold(Player player, BlockPos pos, net.minecraft.core.Direction face) {
      return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(player, pos, face, PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD));
   }

   public static PlayerInteractEvent.RightClickBlock onRightClickBlock(Player player, InteractionHand hand, BlockPos pos, net.minecraft.world.phys.BlockHitResult hit) {
      return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, pos, hit));
   }

   public static boolean isLivingOnLadder(BlockState state, Level level, BlockPos pos, LivingEntity entity) {
      return ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)state).isLadder(level, pos, entity);
   }

    public static boolean canCropGrow(Level level, BlockPos pos, BlockState state, boolean def) {
        var ev = new CropGrowEvent.Pre(level, pos, state);
        NeoForge.EVENT_BUS.post(ev);
        return (ev.getResult() == CropGrowEvent.Pre.Result.GROW || (ev.getResult() == CropGrowEvent.Pre.Result.DEFAULT && def));
    }

    public static void fireCropGrowPost(Level level, BlockPos pos, BlockState state) {
        NeoForge.EVENT_BUS.post(new CropGrowEvent.Post(level, pos, state, level.getBlockState(pos)));
    }
}
