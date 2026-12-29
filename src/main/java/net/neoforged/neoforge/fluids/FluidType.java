/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.fluids;

import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;

/**
 * Tipo de fluido do NeoForge. Mods criam os seus com {@link #FluidType(Properties)}; para fluidos vanilla e do Fabric
 * o NeoBridge deriva um tipo a partir dos atributos do Fabric ({@link #of(Fluid)}).
 */
public class FluidType {
   public static final int BUCKET_VOLUME = 1000;
   private static final Map<Fluid, FluidType> BY_FLUID = new ConcurrentHashMap<>();
   private final Fluid derivedFrom;
   private final String descriptionId;
   private final int lightLevel;
   private final int density;
   private final int temperature;
   private final int viscosity;
   private final Rarity rarity;
   private final Map<SoundAction, SoundEvent> sounds;
   private DripstoneDripInfo dripInfo;
   private final double motionScale;
   private final boolean canSwim;
   private final boolean canDrown;
   private final boolean canExtinguish;
   private final boolean canHydrate;
   private final boolean supportsBoating;
   private final boolean canPushEntity;
   private final boolean canConvertToSource;
   private final float fallDistanceModifier;
   private final net.minecraft.world.level.pathfinder.PathType pathType;
   private final net.minecraft.world.level.pathfinder.PathType adjacentPathType;

   private static volatile boolean anyOwn;

   public FluidType(FluidType.Properties properties) {
      this.dripInfo = properties.dripInfo;
      this.derivedFrom = null;
      anyOwn = true;
      this.descriptionId = properties.descriptionId;
      this.lightLevel = properties.lightLevel;
      this.density = properties.density;
      this.temperature = properties.temperature;
      this.viscosity = properties.viscosity;
      this.rarity = properties.rarity;
      this.sounds = Map.copyOf(properties.sounds);
      this.motionScale = properties.motionScale;
      this.canSwim = properties.canSwim;
      this.canDrown = properties.canDrown;
      this.canExtinguish = properties.canExtinguish;
      this.canHydrate = properties.canHydrate;
      this.supportsBoating = properties.supportsBoating;
      this.canPushEntity = properties.canPushEntity;
      this.canConvertToSource = properties.canConvertToSource;
      this.fallDistanceModifier = properties.fallDistanceModifier;
      this.pathType = properties.pathType;
      this.adjacentPathType = properties.adjacentPathType;
   }

   private FluidType(Fluid fluid) {
      FluidVariant v = FluidVariant.of(fluid);
      this.derivedFrom = fluid;
      this.descriptionId = fluid == Fluids.EMPTY ? "block.minecraft.air" : null;
      this.lightLevel = FluidVariantAttributes.getLuminance(v);
      this.density = FluidVariantAttributes.isLighterThanAir(v) ? -1000 : 1000;
      this.temperature = FluidVariantAttributes.getTemperature(v);
      this.viscosity = FluidVariantAttributes.getViscosity(v, null);
      this.rarity = Rarity.COMMON;
      Map<SoundAction, SoundEvent> s = new HashMap<>();
      s.put(SoundActions.BUCKET_FILL, FluidVariantAttributes.getFillSound(v));
      s.put(SoundActions.BUCKET_EMPTY, FluidVariantAttributes.getEmptySound(v));
      this.sounds = s;
      this.motionScale = fluid.isSame(Fluids.LAVA) ? 0.0023333333333333335 : 0.014;
      this.canSwim = fluid.isSame(Fluids.WATER);
      this.canDrown = fluid.isSame(Fluids.WATER);
      this.canExtinguish = fluid.isSame(Fluids.WATER);
      this.canHydrate = fluid.isSame(Fluids.WATER);
      this.supportsBoating = fluid.isSame(Fluids.WATER);
      this.canPushEntity = true;
      this.canConvertToSource = fluid.isSame(Fluids.WATER);
      this.fallDistanceModifier = fluid.isSame(Fluids.WATER) ? 0.0F : 0.5F;
      // null: o caminho dos mobs fica o do jogo
      this.pathType = null;
      this.adjacentPathType = null;
   }

   public static FluidType of(Fluid fluid) {
      return BY_FLUID.computeIfAbsent(fluid, FluidType::new);
   }

   public Component getDescription() {
      if (this.derivedFrom != null) {
         return FluidVariantAttributes.getName(FluidVariant.of(this.derivedFrom));
      }

      return Component.translatable(this.getDescriptionId());
   }

   public Component getDescription(FluidStack stack) {
      return stack.getHoverName();
   }

   public String getDescriptionId() {
      if (this.descriptionId != null) {
         return this.descriptionId;
      }

      return this.getDescription().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? t.getKey() : "";
   }

   public String getDescriptionId(FluidStack stack) {
      return this.getDescriptionId();
   }

   public int getLightLevel() {
      return this.lightLevel;
   }

   public int getLightLevel(FluidStack stack) {
      return this.getLightLevel();
   }

   public int getDensity() {
      return this.density;
   }

   public int getDensity(FluidStack stack) {
      return this.getDensity();
   }

   public int getTemperature() {
      return this.temperature;
   }

   public int getTemperature(FluidStack stack) {
      return this.getTemperature();
   }

   public int getViscosity() {
      return this.viscosity;
   }

   public int getViscosity(FluidStack stack) {
      return this.getViscosity();
   }

   public Rarity getRarity() {
      return this.rarity;
   }

   public Rarity getRarity(FluidStack stack) {
      return this.getRarity();
   }

   public boolean isLighterThanAir() {
      return this.density <= 0;
   }

   /** Criado por um mod, e nao deduzido de um fluido que ja existe no jogo. */
   public boolean neobridge$isOwn() {
      return this.derivedFrom == null;
   }

   /** Falso enquanto nenhum mod trouxer fluidos proprios: poupa procura-los a volta de cada entidade. */
   public static boolean neobridge$anyOwn() {
      return anyOwn;
   }

   public final boolean isVanilla() {
      return this == of(Fluids.WATER) || this == of(Fluids.LAVA);
   }

   public void setItemMovement(net.minecraft.world.entity.item.ItemEntity entity) {
      net.minecraft.world.phys.Vec3 v = entity.getDeltaMovement();
      entity.setDeltaMovement(v.x * 0.99F, v.y + (v.y < 0.06F ? 5.0E-4F : 0.0F), v.z * 0.99F);
   }

   public boolean canRideVehicleUnder(Entity vehicle, Entity rider) {
      return this != of(Fluids.WATER) || !vehicle.dismountsUnderwater();
   }

   public int getLightLevel(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos) {
      return this.getLightLevel();
   }

   public int getDensity(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos) {
      return this.getDensity();
   }

   public int getTemperature(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos) {
      return this.getTemperature();
   }

   public int getViscosity(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos) {
      return this.getViscosity();
   }

   public boolean isAir() {
      return this.derivedFrom == Fluids.EMPTY;
   }

   public double motionScale(Entity entity) {
      return this.motionScale;
   }

   public boolean canSwim(Entity entity) {
      return this.canSwim;
   }

   public boolean canDrownIn(net.minecraft.world.entity.LivingEntity entity) {
      return this.canDrown;
   }

   public boolean canExtinguish(Entity entity) {
      return this.canExtinguish;
   }

   public boolean canHydrate(Entity entity) {
      return this.canHydrate;
   }

   public boolean canPushEntity(Entity entity) {
      return this.canPushEntity;
   }

   public float getFallDistanceModifier(Entity entity) {
      return this.fallDistanceModifier;
   }

   public boolean move(net.minecraft.world.level.material.FluidState state, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.phys.Vec3 movementVector, double gravity) {
      return false;
   }

   public boolean canConvertToSource(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.LevelReader reader, net.minecraft.core.BlockPos pos) {
      return this.canConvertToSource;
   }

   public boolean canConvertToSource(FluidStack stack) {
      return this.canConvertToSource;
   }

   public boolean canHydrate(
      net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState source, net.minecraft.core.BlockPos sourcePos
   ) {
      return this.canHydrate;
   }

   public boolean canHydrate(FluidStack stack) {
      return this.canHydrate;
   }

   public boolean canExtinguish(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos) {
      return this.canExtinguish;
   }

   public net.minecraft.world.level.pathfinder.PathType getAdjacentBlockPathType(
      net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Mob mob, net.minecraft.world.level.pathfinder.PathType originalType
   ) {
      return this.adjacentPathType;
   }

   public boolean supportsBoating(net.minecraft.world.entity.vehicle.AbstractBoat boat) {
      return this.supportsBoating;
   }

   public boolean supportsBoating(net.minecraft.world.level.material.FluidState state, net.minecraft.world.entity.vehicle.AbstractBoat boat) {
      return this.supportsBoating(boat);
   }

   public SoundEvent getSound(SoundAction action) {
      SoundEvent s = this.sounds.get(action);
      if (s == null && this.derivedFrom != null && this.derivedFrom.isSame(Fluids.WATER) && action == SoundActions.FLUID_VAPORIZE) {
         return SoundEvents.FIRE_EXTINGUISH;
      }

      return s;
   }

   public SoundEvent getSound(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.BlockGetter getter, net.minecraft.core.BlockPos pos, SoundAction action) {
      return this.getSound(action);
   }

   public net.minecraft.world.level.material.FluidState getStateForPlacement(net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos, FluidStack stack) {
      return stack.getFluid().defaultFluidState();
   }

   public final boolean canBePlacedInLevel(net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.FluidState state) {
      return !state.createLegacyBlock().isAir();
   }

   public net.minecraft.world.level.block.state.BlockState getBlockForFluidState(
      net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.FluidState state
   ) {
      return state.createLegacyBlock();
   }

   public final boolean canBePlacedInLevel(net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos, FluidStack stack) {
      return this.canBePlacedInLevel(getter, pos, this.getStateForPlacement(getter, pos, stack));
   }

   public boolean isVaporizedOnPlacement(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, FluidStack stack) {
      return level.dimensionType().ultraWarm() && this.getStateForPlacement(level, pos, stack).is(net.minecraft.tags.FluidTags.WATER);
   }

   public void onVaporize(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, FluidStack stack) {
      SoundEvent sound = this.getSound(player, level, pos, SoundActions.FLUID_VAPORIZE);
      level.playSound(player, pos, sound != null ? sound : net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);

      for (int l = 0; l < 8; l++) {
         level.addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, pos.getX() + Math.random(), pos.getY() + Math.random(), pos.getZ() + Math.random(), 0.0, 0.0, 0.0);
      }
   }

   public SoundEvent getSound(Entity entity, SoundAction action) {
      return this.getSound(action);
   }

   public SoundEvent getSound(FluidStack stack, SoundAction action) {
      return this.getSound(action);
   }

   public ItemStack getBucket(FluidStack stack) {
      return new ItemStack(stack.getFluid().getBucket());
   }

   @Override
   public String toString() {
      return this.derivedFrom != null
         ? "FluidType[" + net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(this.derivedFrom) + "]"
         : "FluidType[" + this.descriptionId + "]";
   }

   public record DripstoneDripInfo(float chance, net.minecraft.core.particles.ParticleOptions dripParticle, net.minecraft.world.level.block.Block filledCauldron) {
   }

   public DripstoneDripInfo getDripInfo() {
      return this.dripInfo;
   }

   public boolean handleCauldronDrip(Fluid fluid, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos cauldronPos) {
      if (!(fluid instanceof net.minecraft.world.level.material.FlowingFluid flowing) || !fluid.isSource(flowing.getSource(false)) || this.dripInfo == null) {
         return false;
      }

      net.minecraft.world.level.block.state.BlockState filled = this.dripInfo.filledCauldron().defaultBlockState();
      level.setBlockAndUpdate(cauldronPos, filled);
      level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_CHANGE, cauldronPos, net.minecraft.world.level.gameevent.GameEvent.Context.of(filled));
      SoundEvent sound = this.getSound(null, level, cauldronPos, SoundActions.CAULDRON_DRIP);
      if (sound != null) {
         level.playSound(null, cauldronPos, sound, net.minecraft.sounds.SoundSource.BLOCKS, 2.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
      }

      return true;
   }

   public static final class Properties {
      private String descriptionId;
      private int lightLevel = 0;
      private int density = 1000;
      private int temperature = 300;
      private int viscosity = 1000;
      private Rarity rarity = Rarity.COMMON;
      private double motionScale = 0.014;
      private boolean canSwim = true;
      private boolean canDrown = true;
      private boolean canExtinguish = false;
      private boolean canHydrate = false;
      private boolean canPushEntity = true;
      private boolean canConvertToSource = false;
      private float fallDistanceModifier = 0.5F;
      private net.minecraft.world.level.pathfinder.PathType pathType = net.minecraft.world.level.pathfinder.PathType.WATER;
      private net.minecraft.world.level.pathfinder.PathType adjacentPathType = net.minecraft.world.level.pathfinder.PathType.WATER_BORDER;
      private final Map<SoundAction, SoundEvent> sounds = new HashMap<>();
      private DripstoneDripInfo dripInfo;

      public Properties addDripstoneDripping(
         float chance, net.minecraft.core.particles.ParticleOptions dripParticle, net.minecraft.world.level.block.Block cauldron, SoundEvent fillSound
      ) {
         if (fillSound != null) {
            this.sounds.put(SoundActions.CAULDRON_DRIP, fillSound);
         }

         this.dripInfo = new DripstoneDripInfo(chance, dripParticle, cauldron);
         return this;
      }


      private Properties() {
      }

      public static FluidType.Properties create() {
         return new FluidType.Properties();
      }

      public FluidType.Properties descriptionId(String descriptionId) {
         this.descriptionId = descriptionId;
         return this;
      }

      public FluidType.Properties motionScale(double motionScale) {
         this.motionScale = motionScale;
         return this;
      }

      public FluidType.Properties canPushEntity(boolean canPushEntity) {
         this.canPushEntity = canPushEntity;
         return this;
      }

      public FluidType.Properties canSwim(boolean canSwim) {
         this.canSwim = canSwim;
         return this;
      }

      public FluidType.Properties canDrown(boolean canDrown) {
         this.canDrown = canDrown;
         return this;
      }

      public FluidType.Properties fallDistanceModifier(float fallDistanceModifier) {
         this.fallDistanceModifier = fallDistanceModifier;
         return this;
      }

      public FluidType.Properties canExtinguish(boolean canExtinguish) {
         this.canExtinguish = canExtinguish;
         return this;
      }

      public FluidType.Properties canConvertToSource(boolean canConvertToSource) {
         this.canConvertToSource = canConvertToSource;
         return this;
      }

      private boolean supportsBoating;

      public FluidType.Properties supportsBoating(boolean supportsBoating) {
         this.supportsBoating = supportsBoating;
         return this;
      }

      public FluidType.Properties pathType(net.minecraft.world.level.pathfinder.PathType pathType) {
         this.pathType = pathType;
         return this;
      }

      public FluidType.Properties adjacentPathType(net.minecraft.world.level.pathfinder.PathType adjacentPathType) {
         this.adjacentPathType = adjacentPathType;
         return this;
      }

      public FluidType.Properties sound(SoundAction action, SoundEvent sound) {
         this.sounds.put(action, sound);
         return this;
      }

      public FluidType.Properties canHydrate(boolean canHydrate) {
         this.canHydrate = canHydrate;
         return this;
      }

      public FluidType.Properties lightLevel(int lightLevel) {
         this.lightLevel = lightLevel;
         return this;
      }

      public FluidType.Properties density(int density) {
         this.density = density;
         return this;
      }

      public FluidType.Properties temperature(int temperature) {
         this.temperature = temperature;
         return this;
      }

      public FluidType.Properties viscosity(int viscosity) {
         this.viscosity = viscosity;
         return this;
      }

      public FluidType.Properties rarity(Rarity rarity) {
         this.rarity = rarity;
         return this;
      }
   }

   public net.minecraft.world.level.pathfinder.PathType getBlockPathType(
      net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Mob mob, boolean canFluidLog
   ) {
      return this.pathType;
   }

    /**
     * A lazy value which computes the number of fluid types within the
     * registry.
     */
    public static final Lazy<Integer> SIZE = Lazy.of(() -> NeoForgeRegistries.FLUID_TYPES.keySet().size());
}
