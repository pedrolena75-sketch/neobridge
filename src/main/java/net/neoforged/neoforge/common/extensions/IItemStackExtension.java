package net.neoforged.neoforge.common.extensions;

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
      return fuelValues.burnDuration(this.self());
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
      ItemAttributeModifiers modifiers = this.self().get(DataComponents.ATTRIBUTE_MODIFIERS);
      return modifiers != null ? modifiers : this.item().getDefaultAttributeModifiers(this.self());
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
}
