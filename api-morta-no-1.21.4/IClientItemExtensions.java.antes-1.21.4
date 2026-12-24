package net.neoforged.neoforge.client.extensions.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface IClientItemExtensions {
   IClientItemExtensions DEFAULT = new IClientItemExtensions() {
   };
   Map<Item, IClientItemExtensions> NEOBRIDGE$BY_ITEM = new ConcurrentHashMap<>();

   static IClientItemExtensions of(ItemStack stack) {
      return of(stack.getItem());
   }

   static IClientItemExtensions of(Item item) {
      return NEOBRIDGE$BY_ITEM.getOrDefault(item, DEFAULT);
   }

   default BlockEntityWithoutLevelRenderer getCustomRenderer() {
      return net.minecraft.client.Minecraft.getInstance().getItemRenderer().blockEntityRenderer;
   }

   default HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
      return original;
   }

   default int getDefaultDyeColor(ItemStack stack) {
      return 0;
   }

   default boolean shouldSpreadAsEntity(ItemStack stack) {
      return true;
   }

}
