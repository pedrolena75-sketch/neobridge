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
      return stack.is(net.minecraft.tags.ItemTags.DYEABLE)
         ? net.minecraft.util.FastColor.ARGB32.opaque(net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, net.minecraft.world.item.component.DyedItemColor.LEATHER_COLOR))
         : -1;
   }

   default boolean shouldSpreadAsEntity(ItemStack stack) {
      return true;
   }

   default net.minecraft.client.gui.Font getFont(ItemStack stack, FontContext context) {
      return null;
   }

   default HumanoidModel.ArmPose getArmPose(LivingEntity entityLiving, net.minecraft.world.InteractionHand hand, ItemStack itemStack) {
      return null;
   }

   default boolean applyForgeHandTransform(
      com.mojang.blaze3d.vertex.PoseStack poseStack,
      net.minecraft.client.player.LocalPlayer player,
      net.minecraft.world.entity.HumanoidArm arm,
      ItemStack itemInHand,
      float partialTick,
      float equipProcess,
      float swingProcess
   ) {
      return false;
   }

   /** O modelo da armadura, ja na pose do modelo original quando e humanoide. */
   default net.minecraft.client.model.Model getGenericArmorModel(
      LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original
   ) {
      HumanoidModel<?> own = this.getHumanoidArmorModel(livingEntity, itemStack, equipmentSlot, original);
      if (own != original) {
         net.neoforged.neoforge.client.ClientHooks.copyModelProperties(original, own);
      }

      return own;
   }

   default void setupModelAnimations(
      LivingEntity livingEntity,
      ItemStack itemStack,
      EquipmentSlot equipmentSlot,
      net.minecraft.client.model.Model model,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
   }

   default void renderHelmetOverlay(ItemStack stack, net.minecraft.world.entity.player.Player player, int width, int height, float partialTick) {
   }

   default boolean shouldBobAsEntity(ItemStack stack) {
      return true;
   }

   default int getArmorLayerTintColor(
      ItemStack stack, LivingEntity entity, net.minecraft.world.item.ArmorMaterial.Layer layer, int layerIdx, int fallbackColor
   ) {
      return layer.dyeable() ? fallbackColor : -1;
   }

   enum FontContext {
      ITEM_COUNT,
      TOOLTIP,
      SELECTED_ITEM_NAME
   }
}
