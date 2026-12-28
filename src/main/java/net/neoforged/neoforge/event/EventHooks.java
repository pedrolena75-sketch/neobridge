package net.neoforged.neoforge.event;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import com.mojang.authlib.GameProfile;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.portal.PortalShape;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PermissionsChangedEvent;
import net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Os ganchos que mods chamam diretamente; disparam os mesmos eventos que o NeoForge. */
public final class EventHooks {
   private EventHooks() {
   }

   public static boolean doPlayerHarvestCheck(Player player, BlockState state, BlockGetter level, BlockPos pos) {
      return NeoForge.EVENT_BUS.post(new PlayerEvent.HarvestCheck(player, state, level, pos, player.hasCorrectToolForDrops(state))).canHarvest();
   }

   public static boolean canEntityGrief(Level level, Entity entity) {
      return level instanceof net.minecraft.server.level.ServerLevel server && canEntityGrief(server, entity);
   }

   /** A forma do 1.21.4: as regras do jogo so existem no servidor. */
   public static boolean canEntityGrief(net.minecraft.server.level.ServerLevel level, Entity entity) {
      if (entity == null) {
         return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
      }

      return NeoForge.EVENT_BUS.post(new EntityMobGriefingEvent(level, entity)).canGrief();
   }

   public static float getBreakSpeed(Player player, BlockState state, float original, BlockPos pos) {
      PlayerEvent.BreakSpeed event = NeoForge.EVENT_BUS.post(new PlayerEvent.BreakSpeed(player, state, original, pos));
      return event.isCanceled() ? -1.0F : event.getNewSpeed();
   }

   public static void firePlayerCraftingEvent(Player player, ItemStack crafted, Container craftMatrix) {
      NeoForge.EVENT_BUS.post(new PlayerEvent.ItemCraftedEvent(player, crafted, craftMatrix));
   }

   public static void firePlayerSmeltedEvent(Player player, ItemStack smelted) {
      firePlayerSmeltedEvent(player, smelted, smelted.getCount());
   }

   public static void firePlayerSmeltedEvent(Player player, ItemStack smelted, int amountRemoved) {
      NeoForge.EVENT_BUS.post(new PlayerEvent.ItemSmeltedEvent(player, smelted, amountRemoved));
   }

   /** @return true se o evento foi cancelado */
   public static boolean onBlockPlace(Entity entity, BlockSnapshot blockSnapshot, Direction direction) {
      BlockState placedAgainst = blockSnapshot.getLevel().getBlockState(blockSnapshot.getPos().relative(direction.getOpposite()));
      return NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(blockSnapshot, placedAgainst, entity)).isCanceled();
   }

   public static boolean onMultiBlockPlace(Entity entity, List<BlockSnapshot> blockSnapshots, Direction direction) {
      BlockSnapshot snap = blockSnapshots.get(0);
      BlockState placedAgainst = snap.getLevel().getBlockState(snap.getPos().relative(direction.getOpposite()));
      return NeoForge.EVENT_BUS.post(new BlockEvent.EntityMultiPlaceEvent(blockSnapshots, placedAgainst, entity)).isCanceled();
   }

   public static SpawnGroupData finalizeMobSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnType, SpawnGroupData spawnData) {
      return mob.finalizeSpawn(level, difficulty, spawnType, spawnData);
   }

   public static BonemealEvent fireBonemealEvent(Player player, Level level, BlockPos pos, BlockState state, ItemStack stack) {
      return NeoForge.EVENT_BUS.post(new BonemealEvent(player, level, pos, state, stack));
   }

   public static int onArrowLoose(ItemStack stack, Level level, Player player, int charge, boolean hasAmmo) {
      return charge;
   }

   public static InteractionResult onArrowNock(ItemStack item, Level level, Player player, InteractionHand hand, boolean hasAmmo) {
      return null;
   }


   public static void onExplosionDetonate(Level level, Explosion explosion, List<Entity> list, double diameter) {
   }

   public static boolean onExplosionStart(Level level, Explosion explosion) {
      return false;
   }

   public static void onPlayerDestroyItem(Player player, ItemStack stack, InteractionHand hand) {
      NeoForge.EVENT_BUS.post(new PlayerDestroyItemEvent(player, stack, hand));
   }

   /** @return true se o impacto foi cancelado */
   public static boolean onProjectileImpact(Projectile projectile, HitResult ray) {
      return NeoForge.EVENT_BUS.post(new ProjectileImpactEvent(projectile, ray)).isCanceled();
   }

   public static PlayLevelSoundEvent.AtEntity onPlaySoundAtEntity(Entity entity, Holder<SoundEvent> name, SoundSource category, float volume, float pitch) {
      return NeoForge.EVENT_BUS.post(new PlayLevelSoundEvent.AtEntity(entity, name, category, volume, pitch));
   }

   public static PlayLevelSoundEvent.AtPosition onPlaySoundAtPosition(Level level, double x, double y, double z, Holder<SoundEvent> name, SoundSource category, float volume, float pitch) {
      return NeoForge.EVENT_BUS.post(new PlayLevelSoundEvent.AtPosition(level, new Vec3(x, y, z), name, category, volume, pitch));
   }

    public static void fireChunkWatch(ServerPlayer entity, LevelChunk chunk, ServerLevel level) {
        NeoForge.EVENT_BUS.post(new ChunkWatchEvent.Watch(entity, chunk, level));
    }

    public static void fireChunkSent(ServerPlayer entity, LevelChunk chunk, ServerLevel level) {
        NeoForge.EVENT_BUS.post(new ChunkWatchEvent.Sent(entity, chunk, level));
    }

    public static void fireChunkUnWatch(ServerPlayer entity, ChunkPos chunkpos, ServerLevel level) {
        NeoForge.EVENT_BUS.post(new ChunkWatchEvent.UnWatch(entity, chunkpos, level));
    }

    public static float onLivingHeal(LivingEntity entity, float amount) {
        LivingHealEvent event = new LivingHealEvent(entity, amount);
        return (NeoForge.EVENT_BUS.post(event).isCanceled() ? 0 : event.getAmount());
    }

    public static Optional<PortalShape> onTrySpawnPortal(LevelAccessor level, BlockPos pos, Optional<PortalShape> size) {
        if (!size.isPresent()) return size;
        return !NeoForge.EVENT_BUS.post(new BlockEvent.PortalSpawnEvent(level, pos, level.getBlockState(pos), size.get())).isCanceled() ? size : Optional.empty();
    }

    public static BlockState onToolUse(BlockState originalState, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
        BlockToolModificationEvent event = new BlockToolModificationEvent(originalState, context, itemAbility, simulate);
        return NeoForge.EVENT_BUS.post(event).isCanceled() ? null : event.getFinalState();
    }

    public static BlockGrowFeatureEvent fireBlockGrowFeature(LevelAccessor level, RandomSource rand, BlockPos pos, Holder<ConfiguredFeature<?, ?>> holder) {
        return NeoForge.EVENT_BUS.post(new BlockGrowFeatureEvent(level, rand, pos, holder));
    }

    public static boolean onPermissionChanged(GameProfile gameProfile, int newLevel, PlayerList playerList) {
        int oldLevel = playerList.getServer().getProfilePermissions(gameProfile);
        ServerPlayer player = playerList.getPlayer(gameProfile.getId());
        if (newLevel != oldLevel && player != null) {
            return NeoForge.EVENT_BUS.post(new PermissionsChangedEvent(player, newLevel, oldLevel)).isCanceled();
        }
        return false;
    }

   /** O nome do Forge para o fireBlockGrowFeature. */
   public static BlockGrowFeatureEvent blockGrowFeature(
      LevelAccessor level, RandomSource rand, BlockPos pos, Holder<ConfiguredFeature<?, ?>> holder
   ) {
      return fireBlockGrowFeature(level, rand, pos, holder);
   }

    public static ItemTooltipEvent onItemTooltip(ItemStack itemStack, Player entityPlayer, List<Component> list, TooltipFlag flags, Item.TooltipContext context) {
        ItemTooltipEvent event = new ItemTooltipEvent(itemStack, entityPlayer, list, flags, context);
        NeoForge.EVENT_BUS.post(event);
        return event;
    }
}
