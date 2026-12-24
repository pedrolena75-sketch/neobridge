package net.neoforged.neoforge.client.loading;

public final class NoVizFallback {
   private static long WINDOW;
   public NoVizFallback() {
   }
   public static java.util.function.LongSupplier windowHandoff(java.util.function.IntSupplier p0, java.util.function.IntSupplier p1, java.util.function.Supplier<java.lang.String> p2, java.util.function.LongSupplier p3) {
      return (java.util.function.LongSupplier)dev.neobridge.runtime.LateLink.stub(java.util.function.LongSupplier.class, null, NoVizFallback.class, "net/neoforged/neoforge/client/loading/NoVizFallback", "windowHandoff");
   }
   public static java.util.function.Supplier<net.minecraft.client.gui.screens.LoadingOverlay> loadingOverlay(java.util.function.Supplier<net.minecraft.client.Minecraft> p0, java.util.function.Supplier<net.minecraft.server.packs.resources.ReloadInstance> p1, java.util.function.Consumer<java.util.Optional<java.lang.Throwable>> p2, boolean p3) {
      return (java.util.function.Supplier<net.minecraft.client.gui.screens.LoadingOverlay>)dev.neobridge.runtime.LateLink.stub(java.util.function.Supplier.class, null, NoVizFallback.class, "net/neoforged/neoforge/client/loading/NoVizFallback", "loadingOverlay");
   }
   public static java.lang.Boolean windowPositioning(java.util.Optional<com.mojang.blaze3d.platform.Monitor> p0, java.util.function.IntConsumer p1, java.util.function.IntConsumer p2, java.util.function.IntConsumer p3, java.util.function.IntConsumer p4) {
      return (java.lang.Boolean)dev.neobridge.runtime.LateLink.stub(java.lang.Boolean.class, null, NoVizFallback.class, "net/neoforged/neoforge/client/loading/NoVizFallback", "windowPositioning");
   }
   public static java.lang.String glVersion() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, NoVizFallback.class, "net/neoforged/neoforge/client/loading/NoVizFallback", "glVersion");
   }
}
