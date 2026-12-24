package net.neoforged.neoforge.client.event;

public class GatherEffectScreenTooltipsEvent extends net.neoforged.bus.api.Event {
   protected net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> screen;
   protected net.minecraft.world.effect.MobEffectInstance effectInst;
   protected java.util.List<net.minecraft.network.chat.Component> tooltip;
   public GatherEffectScreenTooltipsEvent(net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> p0, net.minecraft.world.effect.MobEffectInstance p1, java.util.List<net.minecraft.network.chat.Component> p2) {
      this.screen = p0;
      this.effectInst = p1;
      this.tooltip = p2;
   }
   public net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> getScreen() {
      return this.screen;
   }
   public net.minecraft.world.effect.MobEffectInstance getEffectInstance() {
      return (net.minecraft.world.effect.MobEffectInstance)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.effect.MobEffectInstance.class, this, GatherEffectScreenTooltipsEvent.class, "net/neoforged/neoforge/client/event/GatherEffectScreenTooltipsEvent", "getEffectInstance");
   }
   public java.util.List<net.minecraft.network.chat.Component> getTooltip() {
      return this.tooltip;
   }
}
