/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.LevelReader;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.common.ItemAbility;

/** Inclui tambem os atalhos com Supplier de MutableDataComponentHolder (DeferredHolder de componentes). */
public interface IItemStackExtension {
   private ItemStack self() {
      return (ItemStack)(Object)this;
   }

   private IItemExtension item() {
      return (IItemExtension)(Object)this.self().getItem();
   }

   default <T, C> T getCapability(ItemCapability<T, C> capability, C context) {
      return capability.getCapability(this.self(), context);
   }

   default <T> T getCapability(ItemCapability<T, Void> capability) {
      return capability.getCapability(this.self(), null);
   }

   default boolean canPerformAction(ItemAbility itemAbility) {
      return this.item().canPerformAction(this.self(), itemAbility);
   }

   default int getEnchantmentLevel(Holder<Enchantment> enchantment) {
      return this.item().getEnchantmentLevel(this.self(), enchantment);
   }

   default int getBurnTime(RecipeType<?> recipeType) {
      net.minecraft.server.MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      return server == null ? 0 : this.getBurnTime(recipeType, server.fuelValues());
   }

   /** A forma do 1.21.4. O FuelValuesMixin ja junta o data map, o getBurnTime do item e o evento. */
   default int getBurnTime(RecipeType<?> recipeType, net.minecraft.world.level.block.entity.FuelValues fuelValues) {
      return dev.neobridge.ext.FuelUse.with(recipeType, () -> fuelValues.burnDuration(this.self()));
   }

   /** O nome do 1.21.4. */
   default ItemStack getCraftingRemainder() {
      return this.getCraftingRemainingItem();
   }

   default ItemStack getCraftingRemainingItem() {
      return this.item().getCraftingRemainingItem(this.self());
   }

   default boolean hasCraftingRemainingItem() {
      return this.item().hasCraftingRemainingItem(this.self());
   }

   default boolean isRepairable() {
      return this.item().isRepairable(this.self());
   }

   default boolean isPiglinCurrency() {
      return this.item().isPiglinCurrency(this.self());
   }

   default boolean isComponentsPatchEmpty() {
      return this.self().getComponentsPatch().isEmpty();
   }

   default boolean doesSneakBypassUse(LevelReader level, BlockPos pos, Player player) {
      return this.self().isEmpty() || this.item().doesSneakBypassUse(this.self(), level, pos, player);
   }

   default ItemAttributeModifiers getAttributeModifiers() {
      ItemAttributeModifiers modifiers = this.self().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
      if (modifiers.modifiers().isEmpty()) {
         modifiers = this.item().getDefaultAttributeModifiers(this.self());
      }

      return net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.ItemAttributeModifierEvent(this.self(), modifiers)).build();
   }

   default FoodProperties getFoodProperties(LivingEntity entity) {
      return this.item().getFoodProperties(this.self(), entity);
   }

   default ItemEnchantments getTagEnchantments() {
      return this.self().getEnchantments();
   }

   default ItemEnchantments getAllEnchantments(HolderLookup.RegistryLookup<Enchantment> lookup) {
      return this.item().getAllEnchantments(this.self(), lookup);
   }

   default void hurtAndBreak(int amount, ServerLevel level, LivingEntity entity, Consumer<Item> onBroken) {
      this.self().hurtAndBreak(amount, level, entity instanceof ServerPlayer sp ? sp : null, onBroken);
   }

   default InteractionResult onItemUseFirst(UseOnContext context) {
      return this.item().onItemUseFirst(this.self(), context);
   }

   default boolean supportsEnchantment(Holder<Enchantment> enchantment) {
      return this.item().supportsEnchantment(this.self(), enchantment);
   }

   default boolean isPrimaryItemFor(Holder<Enchantment> enchantment) {
      return this.item().isPrimaryItemFor(this.self(), enchantment);
   }

   default boolean canEquip(EquipmentSlot armorType, LivingEntity entity) {
      return this.item().canEquip(this.self(), armorType, entity);
   }

   default int getEntityLifespan(net.minecraft.world.level.Level level) {
      return this.item().getEntityLifespan(this.self(), level);
   }

   default int getAllEnchantmentsLevel(Holder<Enchantment> enchantment) {
      return EnchantmentHelper.getItemEnchantmentLevel(enchantment, this.self());
   }

   default <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
      return this.self().get(type.get());
   }

   default <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T defaultValue) {
      return this.self().getOrDefault(type.get(), defaultValue);
   }

   default boolean has(Supplier<? extends DataComponentType<?>> type) {
      return this.self().has(type.get());
   }

    default boolean isBookEnchantable(ItemStack book) {
        return ((IItemExtension)self().getItem()).isBookEnchantable(self(), book);
    }

    default float getXpRepairRatio() {
        return ((IItemExtension)self().getItem()).getXpRepairRatio(self());
    }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   default boolean shouldCauseBlockBreakReset(ItemStack newStack) {
      return ((IItemExtension)self().getItem()).shouldCauseBlockBreakReset(self(), newStack);
   }

   @Nullable
   default EquipmentSlot getEquipmentSlot() {
      return ((IItemExtension)self().getItem()).getEquipmentSlot(self());
   }

   default boolean canDisableShield(ItemStack shield, LivingEntity entity, LivingEntity attacker) {
      return ((IItemExtension)self().getItem()).canDisableShield(self(), shield, entity, attacker);
   }

   default boolean onEntitySwing(LivingEntity entity, InteractionHand hand) {
      return ((IItemExtension)self().getItem()).onEntitySwing(self(), entity, hand);
   }

   default void onStopUsing(LivingEntity entity, int count) {
      ((IItemExtension)self().getItem()).onStopUsing(self(), entity, count);
   }

   default boolean onEntityItemUpdate(ItemEntity entity) {
      return ((IItemExtension)self().getItem()).onEntityItemUpdate(self(), entity);
   }

   default void onAnimalArmorTick(Level level, Mob horse) {
      ((IItemExtension)self().getItem()).onAnimalArmorTick(self(), level, horse);
   }

   default boolean onDroppedByPlayer(Player player) {
      return ((IItemExtension)self().getItem()).onDroppedByPlayer(self(), player);
   }

   default Component getHighlightTip(Component displayName) {
      return ((IItemExtension)self().getItem()).getHighlightTip(self(), displayName);
   }

   default boolean isCombineRepairable() {
      return ((IItemExtension)self().getItem()).isCombineRepairable(self());
   }

   default boolean makesPiglinsNeutral(LivingEntity wearer) {
      return ((IItemExtension)self().getItem()).makesPiglinsNeutral(self(), wearer);
   }

   default boolean isGazeDisguise(Player player, @Nullable LivingEntity entity) {
      return ((IItemExtension)self().getItem()).isGazeDisguise(self(), player, entity);
   }

   default boolean canWalkOnPowderedSnow(LivingEntity wearer) {
      return ((IItemExtension)self().getItem()).canWalkOnPowderedSnow(self(), wearer);
   }

   default AABB getSweepHitBox(Player player, Entity target) {
      return ((IItemExtension)self().getItem()).getSweepHitBox(self(), player, target);
   }

   default void onDestroyed(ItemEntity itemEntity, DamageSource damageSource) {
      ((IItemExtension)self().getItem()).onDestroyed(itemEntity, damageSource);
   }

   default boolean isNotReplaceableByPickAction(Player player, int inventorySlot) {
      return ((IItemExtension)self().getItem()).isNotReplaceableByPickAction(self(), player, inventorySlot);
   }

   default boolean canGrindstoneRepair() {
      return ((IItemExtension)self().getItem()).canGrindstoneRepair(self());
   }
}
