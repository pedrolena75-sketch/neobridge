package net.neoforged.neoforge.common.extensions;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.registry.FuelRegistry;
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
      return this.onEntitySwing(stack, entity);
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
      return this.self().hasCraftingRemainingItem();
   }

   default ItemStack getCraftingRemainingItem(ItemStack itemStack) {
      Item remainder = this.self().getCraftingRemainingItem();
      return remainder == null ? ItemStack.EMPTY : new ItemStack(remainder);
   }

   default boolean isRepairable(ItemStack stack) {
      return stack.isDamageableItem();
   }

   /** Asas de mods (elytra do Mekanism, MekaSuit): ligadas ao voo pelo ElytraBridge. */
   default boolean canElytraFly(ItemStack stack, LivingEntity entity) {
      return this.self() instanceof net.minecraft.world.item.ElytraItem && net.minecraft.world.item.ElytraItem.isFlyEnabled(stack);
   }

   default boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
      if (!(this.self() instanceof net.minecraft.world.item.ElytraItem)) {
         return false;
      }

      if (!entity.level().isClientSide) {
         int nextFlightTick = flightTicks + 1;
         if (nextFlightTick % 10 == 0) {
            if (nextFlightTick % 20 == 0) {
               stack.hurtAndBreak(1, entity, EquipmentSlot.CHEST);
            }

            entity.gameEvent(net.minecraft.world.level.gameevent.GameEvent.ELYTRA_GLIDE);
         }
      }

      return true;
   }

   default int getBurnTime(ItemStack itemStack, RecipeType<?> recipeType) {
      Integer time = FuelRegistry.INSTANCE.get(this.self());
      return time == null ? 0 : time;
   }

   default int getMaxStackSize(ItemStack stack) {
      return stack.getMaxStackSize();
   }

   default boolean isNotReplaceableByPickAction(ItemStack stack, Player player, int inventorySlot) {
      return stack.isEnchanted();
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
      return !stack.has(net.minecraft.core.component.DataComponents.FIRE_RESISTANT) || !source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE);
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
      return this.self().getDefaultAttributeModifiers();
   }

   default int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
      return stack.getEnchantments().getLevel(enchantment);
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
      return stack.getItem() instanceof net.minecraft.world.item.ArmorItem armor && armor.getMaterial().is(net.minecraft.world.item.ArmorMaterials.GOLD);
   }

   default void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
   }

   /** Padrao antigo de registo de renderizadores; o NeoBridge chama-o no arranque do cliente. */
   default void initializeClient(Consumer<?> consumer) {
   }

   default boolean onDroppedByPlayer(ItemStack stack, Player player) {
      return true;
   }

   default net.minecraft.network.chat.Component getHighlightTip(ItemStack stack, net.minecraft.network.chat.Component displayName) {
      return displayName;
   }

   default float getXpRepairRatio(ItemStack stack) {
      return 1.0F;
   }

   default boolean hasCustomEntity(ItemStack stack) {
      return false;
   }

   default net.minecraft.world.entity.Entity createEntity(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity location, ItemStack stack) {
      return null;
   }

   default boolean isBookEnchantable(ItemStack stack, ItemStack book) {
      return true;
   }

   default net.minecraft.resources.ResourceLocation getArmorTexture(
      ItemStack stack,
      net.minecraft.world.entity.Entity entity,
      net.minecraft.world.entity.EquipmentSlot slot,
      net.minecraft.world.item.ArmorMaterial.Layer layer,
      boolean innerModel
   ) {
      return null;
   }

   default boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
      return false;
   }

   default int getDamage(ItemStack stack) {
      return net.minecraft.util.Mth.clamp(stack.getOrDefault(net.minecraft.core.component.DataComponents.DAMAGE, 0), 0, stack.getMaxDamage());
   }

   default int getMaxDamage(ItemStack stack) {
      return stack.getOrDefault(net.minecraft.core.component.DataComponents.MAX_DAMAGE, 0);
   }

   default boolean isDamaged(ItemStack stack) {
      return stack.getDamageValue() > 0;
   }

   default void setDamage(ItemStack stack, int damage) {
      stack.set(net.minecraft.core.component.DataComponents.DAMAGE, net.minecraft.util.Mth.clamp(damage, 0, stack.getMaxDamage()));
   }

   default boolean isDamageable(ItemStack stack) {
      return stack.has(net.minecraft.core.component.DataComponents.MAX_DAMAGE)
         && stack.has(net.minecraft.core.component.DataComponents.DAMAGE)
         && !stack.has(net.minecraft.core.component.DataComponents.UNBREAKABLE);
   }

   default int getEnchantmentValue(ItemStack stack) {
      return this.self().getEnchantmentValue();
   }

   default boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
      return oldStack == newStack || !oldStack.isEmpty() && !newStack.isEmpty() && ItemStack.isSameItem(oldStack, newStack);
   }

   default boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
      return this instanceof net.minecraft.world.item.AxeItem;
   }

   default void onAnimalArmorTick(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.Mob animal) {
   }

   default <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<net.minecraft.world.item.Item> onBroken) {
      return amount;
   }

   default void onDestroyed(net.minecraft.world.entity.item.ItemEntity itemEntity, net.minecraft.world.damagesource.DamageSource source) {
      this.self().onDestroyed(itemEntity);
   }

   default boolean isEnderMask(ItemStack stack, Player player, net.minecraft.world.entity.monster.EnderMan enderMan) {
      return stack.is(net.minecraft.world.item.Items.CARVED_PUMPKIN);
   }

   default boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
      return stack.is(net.minecraft.world.item.Items.LEATHER_BOOTS);
   }

   default net.minecraft.world.phys.AABB getSweepHitBox(ItemStack stack, Player player, net.minecraft.world.entity.Entity target) {
      return target.getBoundingBox().inflate(1.0, 0.25, 1.0);
   }

   default boolean canGrindstoneRepair(ItemStack stack) {
      return false;
   }

   default ItemStack applyEnchantments(ItemStack stack, java.util.List<net.minecraft.world.item.enchantment.EnchantmentInstance> enchantments) {
      ItemStack result = stack.is(net.minecraft.world.item.Items.BOOK) ? stack.transmuteCopy(net.minecraft.world.item.Items.ENCHANTED_BOOK) : stack;
      enchantments.forEach(e -> result.enchant(e.enchantment, e.level));
      return result;
   }
}
