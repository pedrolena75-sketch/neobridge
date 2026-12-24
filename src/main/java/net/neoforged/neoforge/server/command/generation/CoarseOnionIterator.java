package net.neoforged.neoforge.server.command.generation;

public class CoarseOnionIterator extends com.google.common.collect.AbstractIterator<net.minecraft.world.level.ChunkPos> {
   private int radius;
   private int cellSize;
   private net.neoforged.neoforge.server.command.generation.OnionIterator cells;
   private net.neoforged.neoforge.server.command.generation.CoarseOnionIterator.CellIterator cell;
   public CoarseOnionIterator(int p0, int p1) {
      this.radius = p0;
      this.cellSize = p1;
      this.cells = null;
   }
   protected net.minecraft.world.level.ChunkPos computeNext() {
      return null;
   }
   private net.neoforged.neoforge.server.command.generation.CoarseOnionIterator.CellIterator createCellIterator(net.minecraft.world.level.ChunkPos p0) {
      return null;
   }

   final static class CellIterator implements java.util.Iterator<net.minecraft.world.level.ChunkPos> {
      private int x0;
      private int x1;
      private int z1;
      private int x;
      private int z;
      private CellIterator(int p0, int p1, int p2, int p3) {
         this.x0 = p0;
         this.x1 = p1;
         this.z1 = p2;
      }
      public boolean hasNext() {
         return false;
      }
      public net.minecraft.world.level.ChunkPos next() {
         return null;
      }
   }
}
