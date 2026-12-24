package net.neoforged.neoforge.client.model.renderable;

public interface IRenderable<T> {
   public abstract void render(com.mojang.blaze3d.vertex.PoseStack p0, net.minecraft.client.renderer.MultiBufferSource p1, net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup p2, int p3, int p4, float p5, T p6);
   public default net.neoforged.neoforge.client.model.renderable.IRenderable<net.minecraft.util.Unit> withContext(T p0) {
      return (net.neoforged.neoforge.client.model.renderable.IRenderable<net.minecraft.util.Unit>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.renderable.IRenderable.class, this, IRenderable.class, "net/neoforged/neoforge/client/model/renderable/IRenderable", "withContext");
   }
}
