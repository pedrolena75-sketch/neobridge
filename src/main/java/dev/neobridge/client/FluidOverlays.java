package dev.neobridge.client;

import dev.neobridge.NeoBridge;
import dev.neobridge.compat.Overrides;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

/** Blocos de mods por tras dos quais a agua se desenha como atras do vidro (shouldDisplayFluidOverlay). */
public final class FluidOverlays {
   private FluidOverlays() {
   }

   public static void install() {
      ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
         for (Block block : BuiltInRegistries.BLOCK) {
            if (Overrides.has(block, "shouldDisplayFluidOverlay")) {
               // shortcut: a Fabric API decide por bloco, nao por posicao; chega enquanto nenhum mod olhar para o mundo aqui
               FluidRenderHandlerRegistry.INSTANCE.setBlockTransparency(block, overlay(block));
            }
         }
      });
   }

   private static boolean overlay(Block block) {
      try {
         return ((IBlockExtension)block).shouldDisplayFluidOverlay(
            block.defaultBlockState(), null, BlockPos.ZERO, Fluids.WATER.defaultFluidState()
         );
      } catch (RuntimeException | LinkageError e) {
         NeoBridge.LOG.debug("Agua: {} nao soube responder sem mundo ({})", block, e.toString());
         return false;
      }
   }
}
