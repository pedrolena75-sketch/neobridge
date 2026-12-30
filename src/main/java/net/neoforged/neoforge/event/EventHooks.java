package net.neoforged.neoforge.event;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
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
      return NeoForge.EVENT_BUS.post(new PlayerEvent.HarvestCheck(player, state, level, pos)).canHarvest();
   }

   public static boolean canEntityGrief(Level level, Entity entity) {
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
      NeoForge.EVENT_BUS.post(new PlayerEvent.ItemSmeltedEvent(player, smelted));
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

   public static SpawnGroupData finalizeMobSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnData) {
      return mob.finalizeSpawn(level, difficulty, spawnType, spawnData);
   }

   public static BonemealEvent fireBonemealEvent(Player player, Level level, BlockPos pos, BlockState state, ItemStack stack) {
      return NeoForge.EVENT_BUS.post(new BonemealEvent(player, level, pos, state, stack));
   }

   public static int onArrowLoose(ItemStack stack, Level level, Player player, int charge, boolean hasAmmo) {
      return charge;
   }

   public static InteractionResultHolder<ItemStack> onArrowNock(ItemStack item, Level level, Player player, InteractionHand hand, boolean hasAmmo) {
      return null;
   }

   public static EntityTeleportEvent.ChorusFruit onChorusFruitTeleport(LivingEntity entity, double targetX, double targetY, double targetZ) {
      return NeoForge.EVENT_BUS.post(new EntityTeleportEvent.ChorusFruit(entity, targetX, targetY, targetZ));
   }

   public static void onExplosionDetonate(Level level, Explosion explosion, List<Entity> list, double diameter) {
      NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.ExplosionEvent.Detonate(level, explosion, list));
   }

   public static boolean onExplosionStart(Level level, Explosion explosion) {
      return NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.ExplosionEvent.Start(level, explosion)).isCanceled();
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

   /** @return true se um mod impediu o raio de atingir a entidade */
   public static boolean onEntityStruckByLightning(Entity entity, net.minecraft.world.entity.LightningBolt bolt) {
      return NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent(entity, bolt)).isCanceled();
   }

   public static void onLivingConvert(LivingEntity entity, LivingEntity outcome) {
      NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingConversionEvent.Post(entity, outcome));
   }

   /** @return false se um mod nao deixa a criatura transformar-se agora (e pode ter mudado o tempo que falta) */
   public static boolean canLivingConvert(LivingEntity entity, net.minecraft.world.entity.EntityType<? extends LivingEntity> outcome, java.util.function.Consumer<Integer> timer) {
      return !NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingConversionEvent.Pre(entity, outcome, timer)).isCanceled();
   }

   /** O portal que o fogo ia abrir, ou vazio se um mod o recusou. */
   public static java.util.Optional<net.minecraft.world.level.portal.PortalShape> onTrySpawnPortal(
      net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, java.util.Optional<net.minecraft.world.level.portal.PortalShape> size
   ) {
      return size.filter(
         shape -> !NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.PortalSpawnEvent(level, pos, level.getBlockState(pos), shape)).isCanceled()
      );
   }

   /** Um mod a mudar o que uma ferramenta faz a um bloco: o bloco novo, o mesmo se ninguem mexeu, ou null se recusou. */
   public static BlockState onToolUse(
      BlockState originalState, net.minecraft.world.item.context.UseOnContext context, net.neoforged.neoforge.common.ItemAbility itemAbility, boolean simulate
   ) {
      var bus = dev.neobridge.event.ForgeEventBridge.bus();
      if (!bus.hasListeners(net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent.class)) {
         return originalState;
      }

      var event = bus.post(new net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent(originalState, context, itemAbility, simulate));
      return event.isCanceled() ? null : event.getFinalState();
   }

   /** Do Forge. */
   public static Player.BedSleepingProblem onPlayerSleepInBed(Player player, java.util.Optional<BlockPos> pos) {
      return dev.neobridge.event.ForgeEventBridge.sleepInBed(player, pos);
   }

   /** Do Forge. */
   public static boolean onSleepingTimeCheck(Player player, java.util.Optional<BlockPos> pos) {
      return dev.neobridge.event.ForgeEventBridge.sleepingTime(player, pos, !player.level().isDay());
   }

   /** Do Forge: dispara o Finish e devolve o item que fica na mao. */
   public static net.minecraft.world.item.ItemStack onItemUseFinish(
      net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.item.ItemStack item, int duration, net.minecraft.world.item.ItemStack result
   ) {
      return net.neoforged.neoforge.common.NeoForge.EVENT_BUS
         .post(new net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish(entity, item, duration, result))
         .getResultStack();
   }
}
