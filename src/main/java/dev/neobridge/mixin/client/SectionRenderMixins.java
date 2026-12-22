package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.neobridge.client.SectionGeometry;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Caminho vanilla do AddSectionGeometryEvent (sem Sodium). */
public final class SectionRenderMixins {
   private SectionRenderMixins() {
   }

   @Mixin(SectionRenderDispatcher.RenderSection.class)
   public abstract static class Gather {
      @Shadow
      public abstract BlockPos getOrigin();

      @Inject(method = "createCompileTask", at = @At("HEAD"))
      private void neobridge$gather(RenderRegionCache cache, CallbackInfoReturnable<?> cir) {
         BlockPos origin = this.getOrigin();
         SectionGeometry.stash(SectionPos.asLong(origin), SectionGeometry.gather(Minecraft.getInstance().level, origin));
      }
   }

   @Mixin(SectionCompiler.class)
   public abstract static class Compile {
      @Shadow
      private BufferBuilder getOrBeginLayer(Map<RenderType, BufferBuilder> layers, SectionBufferBuilderPack pack, RenderType type) {
         throw new AssertionError();
      }

      @Inject(
         method = "compile",
         // antes de os buffers serem fechados: o ciclo que os fecha e o unico entrySet() deste metodo
         at = @At(value = "INVOKE", target = "Ljava/util/Map;entrySet()Ljava/util/Set;", ordinal = 0)
      )
      private void neobridge$render(
         SectionPos pos,
         RenderChunkRegion region,
         VertexSorting sorting,
         SectionBufferBuilderPack pack,
         CallbackInfoReturnable<SectionCompiler.Results> cir,
         @Local Map<RenderType, BufferBuilder> layers
      ) {
         List<?> renderers = SectionGeometry.take(pos.asLong());
         SectionGeometry.render(renderers, type -> (VertexConsumer)this.getOrBeginLayer(layers, pack, type), region);
      }
   }
}
