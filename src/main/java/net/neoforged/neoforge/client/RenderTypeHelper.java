package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;

public final class RenderTypeHelper {
   private RenderTypeHelper() {
   }

   public static RenderType getEntityRenderType(RenderType chunkRenderType, boolean cull) {
      if (chunkRenderType != RenderType.translucent()) {
         return Sheets.cutoutBlockSheet();
      }

      return Sheets.translucentItemSheet();
   }

   public static RenderType getMovingBlockRenderType(RenderType renderType) {
      return renderType == RenderType.translucent() ? RenderType.translucentMovingBlock() : renderType;
   }

   public static RenderType getFallbackItemRenderType(net.minecraft.world.item.ItemStack stack, net.minecraft.client.resources.model.BakedModel model, boolean cull) {
      return Sheets.translucentItemSheet();
   }

   /** As formas do 1.21.4, sem o "cull": as folhas deixaram de vir aos pares. */
   public static RenderType getEntityRenderType(RenderType chunkRenderType) {
      return getEntityRenderType(chunkRenderType, true);
   }

   public static RenderType getFallbackItemRenderType(net.minecraft.world.item.ItemStack stack, net.minecraft.client.resources.model.BakedModel model) {
      return getFallbackItemRenderType(stack, model, true);
   }
}
