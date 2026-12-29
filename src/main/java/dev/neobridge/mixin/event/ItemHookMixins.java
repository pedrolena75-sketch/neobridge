package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.bridge.BlockClicks;
import dev.neobridge.compat.ItemHooks;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O Minecraft a perguntar aos itens o que o NeoForge lhes pergunta. So muda alguma coisa se o item o reescrever. */
public final class ItemHookMixins {
   private ItemHookMixins() {
   }

   @Mixin(ServerPlayerGameMode.class)
   public abstract static class UseOnBlock {
      @Inject(
         method = "useItemOn",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getMainHandItem()Lnet/minecraft/world/item/ItemStack;", ordinal = 0),
         cancellable = true
      )
      private void neobridge$itemFirst(
         ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir
      ) {
         InteractionResult result = BlockClicks.itemDenied(hit) ? InteractionResult.PASS : ItemHooks.useFirst(player, hand, hit);
         if (result != InteractionResult.PASS) {
            cir.setReturnValue(result);
         }
      }

      @ModifyExpressionValue(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSecondaryUseActive()Z"))
      private boolean neobridge$sneak(boolean sneaking, @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) BlockHitResult hit) {
         return sneaking && !ItemHooks.sneakBypasses(player, hit);
      }

      @ModifyVariable(method = "useItemOn", at = @At("STORE"), index = 9)
      private boolean neobridge$skipBlock(boolean skip, @Local(argsOnly = true) BlockHitResult hit) {
         return BlockClicks.skipBlock(skip, hit);
      }

      @ModifyExpressionValue(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 2))
      private boolean neobridge$skipItem(boolean empty, @Local(argsOnly = true) BlockHitResult hit) {
         return empty || BlockClicks.itemDenied(hit);
      }
   }

   @Mixin(Player.class)
   public abstract static class Attack {
      @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
      private void neobridge$leftClick(Entity target, CallbackInfo ci) {
         ItemStack stack = ((Player)(Object)this).getMainHandItem();
         IItemExtension item = ItemHooks.overriding(stack, "onLeftClickEntity");
         if (item != null && item.onLeftClickEntity(stack, (Player)(Object)this, target)) {
            ci.cancel();
         }
      }

      @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"))
      private AABB neobridge$sweep(AABB box, double x, double y, double z, Operation<AABB> original, @Local(argsOnly = true) Entity target) {
         ItemStack stack = ((Player)(Object)this).getMainHandItem();
         IItemExtension item = ItemHooks.overriding(stack, "getSweepHitBox");
         return item != null ? item.getSweepHitBox(stack, (Player)(Object)this, target) : original.call(box, x, y, z);
      }
   }

   @Mixin(ItemEntity.class)
   public abstract static class Dropped {
      @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
      private void neobridge$tick(CallbackInfo ci) {
         ItemStack stack = ((ItemEntity)(Object)this).getItem();
         IItemExtension item = ItemHooks.overriding(stack, "onEntityItemUpdate");
         if (item != null && item.onEntityItemUpdate(stack, (ItemEntity)(Object)this)) {
            ci.cancel();
         }
      }

      @WrapOperation(
         method = "hurt",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;onDestroyed(Lnet/minecraft/world/entity/item/ItemEntity;)V")
      )
      private void neobridge$destroyed(ItemStack stack, ItemEntity entity, Operation<Void> original, @Local(argsOnly = true) DamageSource source) {
         IItemExtension item = ItemHooks.overriding(stack, "onDestroyed");
         if (item != null) {
            item.onDestroyed(entity, source);
         } else {
            original.call(stack, entity);
         }
      }
   }

   @Mixin(ItemStack.class)
   public abstract static class Stack {
      @ModifyReturnValue(method = "canBeHurtBy", at = @At("RETURN"))
      private boolean neobridge$hurtBy(boolean vanilla, DamageSource source) {
         IItemExtension item = ItemHooks.overriding((ItemStack)(Object)this, "canBeHurtBy");
         return item != null ? item.canBeHurtBy((ItemStack)(Object)this, source) : vanilla;
      }

      @ModifyVariable(
         method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
         at = @At("HEAD"),
         argsOnly = true
      )
      private int neobridge$damage(int amount, int same, ServerLevel level, ServerPlayer player, Consumer<Item> onBroken) {
         ItemStack self = (ItemStack)(Object)this;
         IItemExtension item = ItemHooks.overriding(self, "damageItem");
         return item != null && self.isDamageableItem() ? item.damageItem(self, amount, player, onBroken) : amount;
      }
   }

   /** Os dois metodos sao os que a Fabric API poe no ItemStack: e por eles que passam a bancada, a bigorna e a mesa. */
   @Mixin(ItemStack.class)
   public abstract static class Fabric implements FabricItemStack {
      @Override
      public ItemStack getRecipeRemainder() {
         ItemStack self = (ItemStack)(Object)this;
         IItemExtension item = ItemHooks.overriding(self, "getCraftingRemainingItem");
         if (item == null) {
            return self.getItem().getRecipeRemainder(self);
         }

         return item.hasCraftingRemainingItem(self) ? item.getCraftingRemainingItem(self) : ItemStack.EMPTY;
      }

      @Override
      public boolean canBeEnchantedWith(Holder<Enchantment> enchantment, EnchantingContext context) {
         ItemStack self = (ItemStack)(Object)this;
         IItemExtension item = ItemHooks.overriding(self, "isPrimaryItemFor");
         if (context == EnchantingContext.PRIMARY && item != null) {
            return item.isPrimaryItemFor(self, enchantment);
         }

         item = ItemHooks.overriding(self, "supportsEnchantment");
         if (item == null) {
            return self.getItem().canBeEnchantedWith(self, enchantment, context);
         }

         return item.supportsEnchantment(self, enchantment)
            && (context != EnchantingContext.PRIMARY || self.getItem().canBeEnchantedWith(self, enchantment, context));
      }
   }

   /** Atributos que dependem do que o item tem dentro (modulos do Draconic). */
   @Mixin(ItemStack.class)
   public abstract static class Attributes {
      @WrapOperation(
         method = {
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V",
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V"
         },
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"
         )
      )
      private ItemAttributeModifiers neobridge$byStack(Item vanilla, Operation<ItemAttributeModifiers> original) {
         IItemExtension item = ItemHooks.overriding((ItemStack)(Object)this, "getDefaultAttributeModifiers");
         return item != null ? item.getDefaultAttributeModifiers((ItemStack)(Object)this) : original.call(vanilla);
      }
   }

   @Mixin(Inventory.class)
   public abstract static class PickSlot {
      @WrapOperation(
         method = "getSuitableHotbarSlot",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEnchanted()Z")
      )
      private boolean neobridge$keep(ItemStack stack, Operation<Boolean> original) {
         Inventory self = (Inventory)(Object)this;
         IItemExtension item = ItemHooks.overriding(stack, "isNotReplaceableByPickAction");
         return item != null ? item.isNotReplaceableByPickAction(stack, self.player, self.items.indexOf(stack)) : original.call(stack);
      }
   }

   @Mixin(LivingEntity.class)
   public abstract static class Wearer {
      @Inject(method = "getEquipmentSlotForItem", at = @At("HEAD"), cancellable = true)
      private void neobridge$slot(ItemStack stack, CallbackInfoReturnable<EquipmentSlot> cir) {
         IItemExtension item = ItemHooks.overriding(stack, "getEquipmentSlot");
         EquipmentSlot slot = item == null ? null : item.getEquipmentSlot(stack);
         if (slot != null) {
            cir.setReturnValue(slot);
         }
      }

      @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("HEAD"), cancellable = true)
      private void neobridge$swing(InteractionHand hand, boolean update, CallbackInfo ci) {
         ItemStack stack = ((LivingEntity)(Object)this).getItemInHand(hand);
         IItemExtension item = ItemHooks.overriding(stack, "onEntitySwing");
         if (item != null && item.onEntitySwing(stack, (LivingEntity)(Object)this, hand)) {
            ci.cancel();
         }
      }
   }

   @Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
   public abstract static class Armor {
      @Shadow
      @Final
      private LivingEntity owner;
      @Shadow
      @Final
      private EquipmentSlot slot;

      @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
      private boolean neobridge$canEquip(boolean vanilla, ItemStack stack) {
         IItemExtension item = ItemHooks.overriding(stack, "canEquip");
         return item != null ? item.canEquip(stack, this.slot, this.owner) : vanilla;
      }
   }

   @Mixin(PowderSnowBlock.class)
   public abstract static class Snow {
      @ModifyReturnValue(method = "canEntityWalkOnPowderSnow", at = @At("RETURN"))
      private static boolean neobridge$boots(boolean vanilla, Entity entity) {
         if (vanilla || !(entity instanceof LivingEntity living)) {
            return vanilla;
         }

         ItemStack boots = living.getItemBySlot(EquipmentSlot.FEET);
         IItemExtension item = ItemHooks.overriding(boots, "canWalkOnPowderedSnow");
         return item != null && item.canWalkOnPowderedSnow(boots, living);
      }
   }

   @Mixin(ExperienceOrb.class)
   public abstract static class Repair {
      @WrapOperation(
         method = "repairPlayerItems",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDurabilityToRepairFromXp(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;I)I"
         )
      )
      private int neobridge$ratio(ServerLevel level, ItemStack stack, int amount, Operation<Integer> original) {
         IItemExtension item = ItemHooks.overriding(stack, "getXpRepairRatio");
         return original.call(level, stack, item == null ? amount : (int)(amount * item.getXpRepairRatio(stack)));
      }
   }

   @Mixin(PiglinAi.class)
   public abstract static class Piglins {
      @ModifyReturnValue(method = "isWearingGold", at = @At("RETURN"))
      private static boolean neobridge$neutral(boolean vanilla, LivingEntity wearer) {
         if (!vanilla) {
            for (ItemStack stack : wearer.getArmorAndBodyArmorSlots()) {
               IItemExtension item = ItemHooks.overriding(stack, "makesPiglinsNeutral");
               if (item != null && item.makesPiglinsNeutral(stack, wearer)) {
                  return true;
               }
            }
         }

         return vanilla;
      }

      @ModifyReturnValue(method = "isBarterCurrency", at = @At("RETURN"))
      private static boolean neobridge$currency(boolean vanilla, ItemStack stack) {
         IItemExtension item = ItemHooks.overriding(stack, "isPiglinCurrency");
         return item != null ? item.isPiglinCurrency(stack) : vanilla;
      }
   }

   @Mixin(EnderMan.class)
   public abstract static class Stare {
      @Inject(method = "isLookingAtMe", at = @At("HEAD"), cancellable = true)
      private void neobridge$mask(Player player, CallbackInfoReturnable<Boolean> cir) {
         ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
         IItemExtension item = ItemHooks.overriding(helmet, "isEnderMask");
         if (item != null && item.isEnderMask(helmet, player, (EnderMan)(Object)this)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(ServerPlayer.class)
   public abstract static class Toss {
      @Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true)
      private void neobridge$toss(boolean all, CallbackInfoReturnable<Boolean> cir) {
         ItemStack stack = ((ServerPlayer)(Object)this).getInventory().getSelected();
         IItemExtension item = ItemHooks.overriding(stack, "onDroppedByPlayer");
         if (item != null && !item.onDroppedByPlayer(stack, (ServerPlayer)(Object)this)) {
            cir.setReturnValue(false);
         }
      }
   }

   @Mixin(EnchantmentHelper.class)
   public abstract static class Enchantments {
      @ModifyReturnValue(method = "getItemEnchantmentLevel", at = @At("RETURN"))
      private static int neobridge$level(int written, Holder<Enchantment> enchantment, ItemStack stack) {
         IItemExtension item = ItemHooks.overriding(stack, "getEnchantmentLevel");
         return item != null ? Math.max(written, item.getEnchantmentLevel(stack, enchantment)) : written;
      }

      @ModifyExpressionValue(
         method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"
         )
      )
      private static Object neobridge$all(Object written, @Local(argsOnly = true) ItemStack stack) {
         return ItemHooks.enchantments(stack, (ItemEnchantments)written);
      }

      @ModifyExpressionValue(
         method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;")
      )
      private static Object neobridge$allInSlot(Object written, @Local(argsOnly = true) ItemStack stack) {
         return ItemHooks.enchantments(stack, (ItemEnchantments)written);
      }
   }

   @Mixin(AnvilMenu.class)
   public abstract static class Anvil extends ItemCombinerMenu {
      private Anvil(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access) {
         super(type, id, inventory, access);
      }

      /** Itens que nao aceitam livros encantados na bigorna. */
      @Inject(method = "createResult", at = @At("TAIL"))
      private void neobridge$book(CallbackInfo ci) {
         ItemStack left = this.inputSlots.getItem(0);
         ItemStack right = this.inputSlots.getItem(1);
         IItemExtension item = right.is(Items.ENCHANTED_BOOK) ? ItemHooks.overriding(left, "isBookEnchantable") : null;
         if (item != null && !item.isBookEnchantable(left, right)) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
         }
      }
   }
}
