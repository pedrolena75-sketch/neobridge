package net.neoforged.neoforge.client.gui;

public final class ClientTooltipComponentManager {
   private static com.google.common.collect.ImmutableMap<java.lang.Class<? extends net.minecraft.world.inventory.tooltip.TooltipComponent>, java.util.function.Function<net.minecraft.world.inventory.tooltip.TooltipComponent, net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent>> FACTORIES;
   private ClientTooltipComponentManager() {
   }
   public static net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent createClientTooltipComponent(net.minecraft.world.inventory.tooltip.TooltipComponent p0) {
      return (net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.class, null, ClientTooltipComponentManager.class, "net/neoforged/neoforge/client/gui/ClientTooltipComponentManager", "createClientTooltipComponent");
   }
   public static void init() {
   }
}
