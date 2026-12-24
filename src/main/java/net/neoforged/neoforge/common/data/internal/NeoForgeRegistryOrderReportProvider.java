package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeRegistryOrderReportProvider implements net.minecraft.data.DataProvider {
   private net.minecraft.data.PackOutput output;
   public NeoForgeRegistryOrderReportProvider(net.minecraft.data.PackOutput p0) {
      this.output = p0;
   }
   public java.util.concurrent.CompletableFuture<?> run(net.minecraft.data.CachedOutput p0) {
      return (java.util.concurrent.CompletableFuture<?>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, this, NeoForgeRegistryOrderReportProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeRegistryOrderReportProvider", "run");
   }
   public java.lang.String getName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NeoForgeRegistryOrderReportProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeRegistryOrderReportProvider", "getName");
   }
}
