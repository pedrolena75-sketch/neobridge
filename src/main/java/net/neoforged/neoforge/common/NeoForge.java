package net.neoforged.neoforge.common;

import dev.neobridge.event.BridgeEventBus;
import net.neoforged.bus.api.IEventBus;

public final class NeoForge {
   public static final IEventBus EVENT_BUS = new BridgeEventBus("NeoForge.EVENT_BUS");

   private NeoForge() {
   }

   /** Do Forge (MinecraftForge.registerConfigScreen). So se chama no cliente. */
   public static void registerConfigScreen(java.util.function.Function<net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.screens.Screen> screen) {
      registerConfigScreen((minecraft, parent) -> screen.apply(parent));
   }

   public static void registerConfigScreen(
      java.util.function.BiFunction<net.minecraft.client.Minecraft, net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.screens.Screen> screen
   ) {
      net.neoforged.fml.ModLoadingContext.get()
         .registerExtensionPoint(
            net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory(screen)
         );
   }
}
