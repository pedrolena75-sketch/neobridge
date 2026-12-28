package dev.neobridge.event;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.item.ItemEntity;

/** O que um bloco partido larga, guardado ate os mods responderem ao BlockDropsEvent (ver WorldEventMixins.BlockDrops). */
public final class BlockDropCapture {
   private static final ThreadLocal<BlockDropCapture> CURRENT = new ThreadLocal<>();
   public final List<ItemEntity> items = new ArrayList<>();
   public int experience;

   private BlockDropCapture() {
   }

   /** A captura em curso nesta thread, ou null. */
   public static BlockDropCapture current() {
      return CURRENT.get();
   }

   public static BlockDropCapture run(Runnable breaking) {
      BlockDropCapture capture = new BlockDropCapture();
      CURRENT.set(capture);
      try {
         breaking.run();
      } finally {
         CURRENT.remove();
      }

      return capture;
   }
}
