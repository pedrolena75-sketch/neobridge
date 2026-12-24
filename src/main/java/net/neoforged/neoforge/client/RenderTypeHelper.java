package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;

public final class RenderTypeHelper {
   private RenderTypeHelper() {
   }

   public static RenderType getEntityRenderType(RenderType chunkRenderType, boolean cull) {
      return (RenderType)dev.neobridge.runtime.LateLink.stub(RenderType.class, null, RenderTypeHelper.class, "net/neoforged/neoforge/client/RenderTypeHelper", "getEntityRenderType");
   }

   public static RenderType getMovingBlockRenderType(RenderType renderType) {
      return renderType == RenderType.translucent() ? RenderType.translucentMovingBlock() : renderType;
   }

   public static RenderType getFallbackItemRenderType(net.minecraft.world.item.ItemStack stack, net.minecraft.client.resources.model.BakedModel model, boolean cull) {
      return (RenderType)dev.neobridge.runtime.LateLink.stub(RenderType.class, null, RenderTypeHelper.class, "net/neoforged/neoforge/client/RenderTypeHelper", "getFallbackItemRenderType");
   }
}
