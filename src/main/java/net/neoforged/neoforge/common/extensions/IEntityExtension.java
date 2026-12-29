package net.neoforged.neoforge.common.extensions;

import dev.neobridge.ext.PersistentData;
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
      return false; // a resposta verdadeira esta no EntityExtensionMixin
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
      return true;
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

      // o vanilla so guarda os fluidos com tag; os dos mods quase nunca a tem
      double eye = this.self().getEyeY();
      net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(this.self().getX(), eye, this.self().getZ());
      net.minecraft.world.level.material.FluidState state = this.self().level().getFluidState(pos);
      return !state.isEmpty() && eye < pos.getY() + state.getHeight(this.self().level(), pos)
         ? ((IFluidExtension)state.getType()).getFluidType()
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
      if (self.isInWater() && predicate.test(FluidType.of(Fluids.WATER), self.getFluidHeight(FluidTags.WATER))) {
         return true;
      }

      return self.isInLava() && predicate.test(FluidType.of(Fluids.LAVA), self.getFluidHeight(FluidTags.LAVA));
   }

   default boolean isInFluidType() {
      return this.self().isInWater() || this.self().isInLava();
   }

   default boolean canSwimInFluidType(FluidType type) {
      return type == FluidType.of(Fluids.WATER);
   }

   default boolean canHydrateInFluidType(FluidType type) {
      return type == FluidType.of(Fluids.WATER);
   }

   default boolean isPushedByFluid(FluidType type) {
      return this.self().isPushedByFluid();
   }

   default double getFluidTypeHeight(FluidType type) {
      if (type == FluidType.of(Fluids.WATER)) {
         return this.self().getFluidHeight(FluidTags.WATER);
      }

      return type == FluidType.of(Fluids.LAVA) ? this.self().getFluidHeight(FluidTags.LAVA) : 0.0;
   }
}
