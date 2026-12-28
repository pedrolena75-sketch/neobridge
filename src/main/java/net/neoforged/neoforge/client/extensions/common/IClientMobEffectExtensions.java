package net.neoforged.neoforge.client.extensions.common;

public interface IClientMobEffectExtensions {
   public static final net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions DEFAULT = new net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions() {
   };
   public static net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions of(net.minecraft.world.effect.MobEffectInstance p0) {
      return (net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions.class, null, IClientMobEffectExtensions.class, "net/neoforged/neoforge/client/extensions/common/IClientMobEffectExtensions", "of");
   }
   public static net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions of(net.minecraft.world.effect.MobEffect p0) {
      return (net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions.class, null, IClientMobEffectExtensions.class, "net/neoforged/neoforge/client/extensions/common/IClientMobEffectExtensions", "of");
   }
   public default boolean isVisibleInInventory(net.minecraft.world.effect.MobEffectInstance p0) {
      return false;
   }
   public default boolean isVisibleInGui(net.minecraft.world.effect.MobEffectInstance p0) {
      return false;
   }
   public default boolean renderInventoryIcon(net.minecraft.world.effect.MobEffectInstance p0, net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> p1, net.minecraft.client.gui.GuiGraphics p2, int p3, int p4, int p5) {
      return false;
   }
   public default boolean renderInventoryText(net.minecraft.world.effect.MobEffectInstance p0, net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> p1, net.minecraft.client.gui.GuiGraphics p2, int p3, int p4, int p5) {
      return false;
   }
   public default boolean renderGuiIcon(net.minecraft.world.effect.MobEffectInstance p0, net.minecraft.client.gui.Gui p1, net.minecraft.client.gui.GuiGraphics p2, int p3, int p4, float p5, float p6) {
      return false;
   }
}
