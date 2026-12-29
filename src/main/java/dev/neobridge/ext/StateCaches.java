package dev.neobridge.ext;

import dev.neobridge.NeoBridge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * O Fabric calcula as formas de cada bloco mal ele se regista; o NeoForge, so depois de todos. Um bloco que pergunta por
 * outro do mesmo mod ainda por registar (o sal rosa do Galosphere) falhava e levava o mod.
 */
public final class StateCaches {
   private static List<BlockBehaviour.BlockStateBase> held;

   private StateCaches() {
   }

   public static void hold() {
      held = new ArrayList<>();
   }

   /** Verdadeiro se fica para depois. */
   public static boolean holding(BlockBehaviour.BlockStateBase state) {
      return held != null && held.add(state);
   }

   public static void release() {
      List<BlockBehaviour.BlockStateBase> states = held;
      held = null;
      for (BlockBehaviour.BlockStateBase state : states) {
         try {
            state.initCache();
         } catch (RuntimeException | LinkageError e) {
            NeoBridge.LOG.error("Falha ao calcular as formas de {}", state.getBlock(), e);
         }
      }
   }
}
