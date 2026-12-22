package dev.neobridge.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.neobridge.client.SectionGeometry;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O Sodium ja tem o gancho que usa no NeoForge para esta geometria; na versao Fabric ele vem vazio. */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.fabric.level.FabricLevelRenderHooks", remap = false)
public abstract class SodiumSectionGeometryMixin {
   @Inject(method = "retrieveChunkMeshAppenders", at = @At("HEAD"), cancellable = true, require = 0)
   private void neobridge$gather(Level level, BlockPos origin, CallbackInfoReturnable<List<?>> cir) {
      List<?> renderers = SectionGeometry.gather(level, origin);
      if (!renderers.isEmpty()) {
         cir.setReturnValue(renderers);
      }
   }

   @Inject(method = "runChunkMeshAppenders", at = @At("HEAD"), require = 0)
   private void neobridge$render(List<?> renderers, Function<RenderType, VertexConsumer> layers, @Coerce Object slice, CallbackInfo ci) {
      SectionGeometry.render(renderers, layers, (BlockAndTintGetter)slice);
   }
}
