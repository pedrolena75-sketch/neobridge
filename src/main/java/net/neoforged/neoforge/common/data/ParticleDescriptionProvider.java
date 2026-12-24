package net.neoforged.neoforge.common.data;

public abstract class ParticleDescriptionProvider implements net.minecraft.data.DataProvider {
   private net.minecraft.data.PackOutput.PathProvider particlesPath;
   protected net.neoforged.neoforge.common.data.ExistingFileHelper fileHelper;
   protected java.util.Map<net.minecraft.resources.ResourceLocation, java.util.List<java.lang.String>> descriptions;
   protected ParticleDescriptionProvider(net.minecraft.data.PackOutput p0, net.neoforged.neoforge.common.data.ExistingFileHelper p1) {
      this.particlesPath = null;
      this.fileHelper = p1;
      this.descriptions = null;
   }
   protected abstract void addDescriptions();
   protected void sprite(net.minecraft.core.particles.ParticleType<?> p0, net.minecraft.resources.ResourceLocation p1) {
   }
   protected void spriteSet(net.minecraft.core.particles.ParticleType<?> p0, net.minecraft.resources.ResourceLocation p1, int p2, boolean p3) {
   }
   protected void spriteSet(net.minecraft.core.particles.ParticleType<?> p0, net.minecraft.resources.ResourceLocation p1, net.minecraft.resources.ResourceLocation... p2) {
   }
   protected void spriteSet(net.minecraft.core.particles.ParticleType<?> p0, java.lang.Iterable<net.minecraft.resources.ResourceLocation> p1) {
   }
   public java.util.concurrent.CompletableFuture<?> run(net.minecraft.data.CachedOutput p0) {
      return (java.util.concurrent.CompletableFuture<?>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, this, ParticleDescriptionProvider.class, "net/neoforged/neoforge/common/data/ParticleDescriptionProvider", "run");
   }
   public java.lang.String getName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ParticleDescriptionProvider.class, "net/neoforged/neoforge/common/data/ParticleDescriptionProvider", "getName");
   }
}
