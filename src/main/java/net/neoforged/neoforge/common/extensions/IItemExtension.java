package net.neoforged.neoforge.common.extensions;

import net.neoforged.neoforge.common.CommonHooks;
import java.util.function.Consumer;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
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
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public interface IItemExtension {
   private Item self() {
      return (Item)this;
   }

   default String getCreatorModId(ItemStack itemStack) {
      return BuiltInRegistries.ITEM.getKey(this.self()).getNamespace();
   }

   default boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
      return false;
   }

   default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return !oldStack.equals(newStack);
   }

   default boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
      return !ItemStack.isSameItemSameComponents(oldStack, newStack);
   }

   default boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
      return ItemAbilities.vanillaDefault(stack, itemAbility);
   }

   default boolean hasCraftingRemainingItem(ItemStack stack) {
      return !this.getCraftingRemainingItem(stack).isEmpty();
   }

   default ItemStack getCraftingRemainingItem(ItemStack itemStack) {
      return this.self().getCraftingRemainder();
   }

   /** O nome do 1.21.4. */
   default ItemStack getCraftingRemainder(ItemStack itemStack) {
      return this.getCraftingRemainingItem(itemStack);
   }

   default boolean isRepairable(ItemStack stack) {
      return stack.isDamageableItem();
   }

   /** Asas de mods (elytra do Mekanism, MekaSuit): ligadas ao voo pelo ElytraBridge. */
   default boolean canElytraFly(ItemStack stack, LivingEntity entity) {
      // no 1.21.4 voa quem tiver o componente GLIDER, e a vanilla ja o trata
      return LivingEntity.canGlideUsing(stack, net.minecraft.world.entity.EquipmentSlot.CHEST);
   }

   default boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
      return this.canElytraFly(stack, entity); // o gasto da peca e da vanilla (updateFallFlying)
   }

   default int getBurnTime(ItemStack itemStack, RecipeType<?> recipeType, FuelValues fuelValues) {
      return fuelValues.burnDuration(itemStack);
   }

   default int getMaxStackSize(ItemStack stack) {
      return stack.getMaxStackSize();
   }

   default boolean isNotReplaceableByPickAction(ItemStack stack, Player player, int inventorySlot) {
      return false;
   }

   default boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
      return false;
   }

   default InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
      return InteractionResult.PASS;
   }

   default boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
      return false;
   }

   default boolean canBeHurtBy(ItemStack stack, DamageSource source) {
      return stack.canBeHurtBy(source);
   }

   default FoodProperties getFoodProperties(ItemStack stack, LivingEntity entity) {
      return stack.get(DataComponents.FOOD);
   }

   default boolean canEquip(ItemStack stack, EquipmentSlot armorType, LivingEntity entity) {
      return entity.getEquipmentSlotForItem(stack) == armorType;
   }

   default EquipmentSlot getEquipmentSlot(ItemStack stack) {
      return null;
   }

   default ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
      return stack.getEnchantments();
   }

   default ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
      return this.self().components().getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
   }

   default int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
      return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
   }

   default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return stack.is(net.minecraft.world.item.Items.BOOK) || enchantment.value().isSupportedItem(stack);
   }

   default boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
      return enchantment.value().isPrimaryItem(stack);
   }

   default boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
      return false;
   }

   default int getEntityLifespan(ItemStack itemStack, net.minecraft.world.level.Level level) {
      return 6000;
   }

   default boolean isPiglinCurrency(ItemStack stack) {
      return stack.is(net.minecraft.world.item.Items.GOLD_INGOT);
   }

   default boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
      return stack.is(net.minecraft.tags.ItemTags.PIGLIN_SAFE_ARMOR);
   }

   default void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
   }

   /** Padrao antigo de registo de renderizadores; o NeoBridge chama-o no arranque do cliente. */
   default void initializeClient(Consumer<?> consumer) {
   }

    default String getCreatorModId(HolderLookup.Provider registries, ItemStack itemStack) {
        return CommonHooks.getDefaultCreatorModId(registries, itemStack);
    }

    default boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return true;
    }

    default float getXpRepairRatio(ItemStack stack) {
        return 1f;
    }
}
