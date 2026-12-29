/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.attachment.AttachmentInternals;
import net.neoforged.neoforge.common.SoundAction;
import org.jetbrains.annotations.Nullable;
import dev.neobridge.ext.PersistentData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.EventHooks;
import java.util.Collection;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.fluids.FluidType;

public interface IEntityExtension {
   Map<Entity, Collection<ItemEntity>> NEOBRIDGE$CAPTURED_DROPS = java.util.Collections.synchronizedMap(new WeakHashMap<>());

   private Entity self() {
      return (Entity)this;
   }

   default <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
      return capability.getCapability(this.self(), context);
   }

   /** Fluido em que a entidade esta mais funda (so agua e lava: no Fabric nao ha alturas por tipo de fluido). */
   default FluidType getMaxHeightFluidType() {
      var own = ((dev.neobridge.ext.FluidPhysics.Holder)this).neobridge$fluids();
      if (!own.isEmpty()) {
         return own.object2DoubleEntrySet().stream().max(java.util.Comparator.comparingDouble(e -> e.getDoubleValue())).orElseThrow().getKey();
      }

      Entity entity = this.self();
      if (entity.getFluidHeight(FluidTags.LAVA) > entity.getFluidHeight(FluidTags.WATER)) {
         return FluidType.of(Fluids.LAVA);
      }

      return entity.getFluidHeight(FluidTags.WATER) > 0.0 ? FluidType.of(Fluids.WATER) : FluidType.of(Fluids.EMPTY);
   }

   /**
    * Pacotes que seguem o de spawn quando um jogador passa a ver a entidade (chamado pelo ServerEntityPairingMixin).
    * Por omissao, as entidades com IEntityWithComplexSpawn mandam os seus dados de spawn: e assim que as contraptions
    * do Create chegam ao cliente com a estrutura que se move.
    */
   default void sendPairingData(
      net.minecraft.server.level.ServerPlayer player, java.util.function.Consumer<net.minecraft.network.protocol.common.custom.CustomPacketPayload> bundleBuilder
   ) {
      if (this instanceof net.neoforged.neoforge.entity.IEntityWithComplexSpawn) {
         bundleBuilder.accept(new net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload(this.self()));
      }
   }

   default <T> T getCapability(EntityCapability<T, Void> capability) {
      return capability.getCapability(this.self(), null);
   }

   default CompoundTag getPersistentData() {
      return PersistentData.of(this.self());
   }

   default boolean isMultipartEntity() {
      return false;
   }

   default PartEntity<?>[] getParts() {
      return null;
   }

   default ItemStack getPickedResult(HitResult target) {
      ItemStack result = this.self().getPickResult();
      return result == null ? ItemStack.EMPTY : result;
   }

   default boolean canUpdate() {
      return true;
   }

   default void canUpdate(boolean value) {
   }

   default boolean isAddedToLevel() {
      return this.self().isAlive() && this.self().level() != null;
   }

   default void onAddedToLevel() {
   }

   default void onRemovedFromLevel() {
   }

   default boolean shouldRiderSit() {
      return true;
   }

   default boolean canRiderInteract() {
      return false;
   }

   default boolean canBeRiddenUnderFluidType(FluidType type, Entity rider) {
      return type.canRideVehicleUnder(this.self(), rider);
   }

   default MobCategory getClassification(boolean forSpawnCount) {
      return this.self().getType().getCategory();
   }

   /** NeoForge: captura os ItemEntity gerados enquanto a colecao nao for nula (usado por LivingDropsEvent). */
   default Collection<ItemEntity> captureDrops(Collection<ItemEntity> value) {
      return value == null ? NEOBRIDGE$CAPTURED_DROPS.remove(this.self()) : NEOBRIDGE$CAPTURED_DROPS.put(this.self(), value);
   }

   default Collection<ItemEntity> captureDrops() {
      return NEOBRIDGE$CAPTURED_DROPS.get(this.self());
   }

   default CompoundTag serializeNBT(HolderLookup.Provider provider) {
      CompoundTag tag = new CompoundTag();
      String id = this.self().getEncodeId();
      if (id != null) {
         tag.putString("id", id);
      }

      return this.self().saveWithoutId(tag);
   }

   default void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
      this.self().load(nbt);
   }

   default FluidType getEyeInFluidType() {
      if (this.self().isEyeInFluid(FluidTags.WATER)) {
         return FluidType.of(Fluids.WATER);
      }

      if (this.self().isEyeInFluid(FluidTags.LAVA)) {
         return FluidType.of(Fluids.LAVA);
      }

      // um fluido de um mod, que o jogo nao conhece por etiqueta
      net.minecraft.core.BlockPos eyes = net.minecraft.core.BlockPos.containing(this.self().getX(), this.self().getEyeY(), this.self().getZ());
      net.minecraft.world.level.material.FluidState fluid = this.self().level().getFluidState(eyes);
      return !fluid.isEmpty() && this.self().getEyeY() < eyes.getY() + fluid.getHeight(this.self().level(), eyes)
         ? ((IFluidStateExtension)(Object)fluid).getFluidType()
         : FluidType.of(Fluids.EMPTY);
   }

   default boolean isEyeInFluidType(FluidType type) {
      return type == this.getEyeInFluidType();
   }

   default boolean isInFluidType(FluidType type) {
      return this.isInFluidType((t, height) -> t == type);
   }

   default boolean isInFluidType(BiPredicate<FluidType, Double> predicate) {
      Entity self = this.self();
      for (var e : ((dev.neobridge.ext.FluidPhysics.Holder)this).neobridge$fluids().object2DoubleEntrySet()) {
         if (predicate.test(e.getKey(), e.getDoubleValue())) {
            return true;
         }
      }

      if (self.isInWater() && predicate.test(FluidType.of(Fluids.WATER), self.getFluidHeight(FluidTags.WATER))) {
         return true;
      }

      return self.isInLava() && predicate.test(FluidType.of(Fluids.LAVA), self.getFluidHeight(FluidTags.LAVA));
   }

   default boolean isInFluidType() {
      return this.self().isInWater() || this.self().isInLava() || !((dev.neobridge.ext.FluidPhysics.Holder)this).neobridge$fluids().isEmpty();
   }

   default boolean canSwimInFluidType(FluidType type) {
      return type.canSwim(this.self());
   }

   default boolean canHydrateInFluidType(FluidType type) {
      return type.canHydrate(this.self());
   }

   default boolean isPushedByFluid(FluidType type) {
      return this.self().isPushedByFluid() && type.canPushEntity(this.self());
   }

   default double getFluidTypeHeight(FluidType type) {
      if (type == FluidType.of(Fluids.WATER)) {
         return this.self().getFluidHeight(FluidTags.WATER);
      }

      return type == FluidType.of(Fluids.LAVA)
         ? this.self().getFluidHeight(FluidTags.LAVA)
         : ((dev.neobridge.ext.FluidPhysics.Holder)this).neobridge$fluids().getDouble(type);
   }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   default boolean isInFluidType(FluidState state) {
      return this.isInFluidType(((IFluidStateExtension)(Object)state).getFluidType());
   }

   default boolean canStartSwimming() {
      return !this.getEyeInFluidType().isAir() && this.canSwimInFluidType(this.getEyeInFluidType()) && this.canSwimInFluidType(((IFluidStateExtension)(Object)this.self().level().getFluidState(this.self().blockPosition())).getFluidType());
   }

   default double getFluidMotionScale(FluidType type) {
      return type.motionScale(self());
   }

   default boolean canFluidExtinguish(FluidType type) {
      return type.canExtinguish(self());
   }

   default float getFluidFallDistanceModifier(FluidType type) {
      return type.getFallDistanceModifier(self());
   }

   @Nullable
   default SoundEvent getSoundFromFluidType(FluidType type, SoundAction action) {
      return type.getSound(self(), action);
   }

   default boolean hasCustomOutlineRendering(Player player) {
      return false;
   }

   default void copyAttachmentsFrom(Entity other, boolean isDeath) {
      AttachmentInternals.copyEntityAttachments(other, self(), isDeath);
   }

    default boolean canTrample(ServerLevel level, BlockState state, BlockPos pos, float fallDistance) {
        Entity self = (Entity) this;
        return level.random.nextFloat() < fallDistance - 0.5F
                && self instanceof LivingEntity
                && (self instanceof Player || EventHooks.canEntityGrief(level, self))
                && self.getBbWidth() * self.getBbWidth() * self.getBbHeight() > 0.512F;
    }

    default void revive() {
        ((Entity) this).unsetRemoved();
    }

    /**
     * Returns whether the fluid type the entity is currently in matches
     * the specified condition.
     *
     * @param predicate   a test taking in the fluid type and its height
     * @param forAllTypes {@code true} if all fluid types should match the
     *                    condition instead of at least one
     * @return {@code true} if a fluid type meets the condition, {@code false}
     *         otherwise
     */
    boolean isInFluidType(BiPredicate<FluidType, Double> predicate, boolean forAllTypes);
}
