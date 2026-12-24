package net.neoforged.neoforge.server.command.generation;

public class OnionIterator implements java.util.Iterator<net.minecraft.world.level.ChunkPos> {
   private static final byte EAST = (byte)0;
   private static final byte SOUTH = (byte)0;
   private static final byte WEST = (byte)0;
   private static final byte NORTH = (byte)0;
   private static final byte STOP = (byte)0;
   private int radius;
   private int x;
   private int z;
   private int distance;
   private byte state;
   public OnionIterator(int p0) {
      this.radius = p0;
   }
   public net.minecraft.world.level.ChunkPos next() {
      return null;
   }
   public boolean hasNext() {
      return false;
   }
}
