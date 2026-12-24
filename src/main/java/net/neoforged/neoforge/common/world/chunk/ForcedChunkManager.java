package net.neoforged.neoforge.common.world.chunk;

public class ForcedChunkManager {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   static final net.minecraft.server.level.TicketType<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<net.minecraft.core.BlockPos>> BLOCK = null;
   static final net.minecraft.server.level.TicketType<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<net.minecraft.core.BlockPos>> BLOCK_TICKING = null;
   static final net.minecraft.server.level.TicketType<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<java.util.UUID>> ENTITY = null;
   static final net.minecraft.server.level.TicketType<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<java.util.UUID>> ENTITY_TICKING = null;
   private static boolean initialised;
   private static java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.common.world.chunk.TicketController> controllers;
   public ForcedChunkManager() {
   }
   public static synchronized void init() {
   }
   public static boolean hasForcedChunks(net.minecraft.server.level.ServerLevel p0) {
      return false;
   }
   static <T extends java.lang.Comparable<? super T>> boolean forceChunk(net.minecraft.server.level.ServerLevel p0, net.minecraft.resources.ResourceLocation p1, T p2, int p3, int p4, boolean p5, boolean p6, net.minecraft.server.level.TicketType<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>> p7, java.util.function.Function<net.minecraft.world.level.ForcedChunksSavedData, net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker<T>> p8) {
      return false;
   }
   private static <T extends java.lang.Comparable<? super T>> void forceChunk(net.minecraft.server.level.ServerLevel p0, net.minecraft.world.level.ChunkPos p1, net.minecraft.server.level.TicketType<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>> p2, net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T> p3, boolean p4, boolean p5) {
   }
   public static void reinstatePersistentChunks(net.minecraft.server.level.ServerLevel p0, net.minecraft.world.level.ForcedChunksSavedData p1) {
   }
   private static <T extends java.lang.Comparable<? super T>> java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<T, net.neoforged.neoforge.common.world.chunk.TicketSet>> gatherTicketsById(net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker<T> p0) {
      return (java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<T, net.neoforged.neoforge.common.world.chunk.TicketSet>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, null, ForcedChunkManager.class, "net/neoforged/neoforge/common/world/chunk/ForcedChunkManager", "gatherTicketsById");
   }
   private static <T extends java.lang.Comparable<? super T>> void gatherTicketsById(java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> p0, java.util.function.Function<net.neoforged.neoforge.common.world.chunk.TicketSet, it.unimi.dsi.fastutil.longs.LongSet> p1, java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Map<T, net.neoforged.neoforge.common.world.chunk.TicketSet>> p2) {
   }
   private static <T extends java.lang.Comparable<? super T>> void reinstatePersistentChunks(net.minecraft.server.level.ServerLevel p0, net.minecraft.server.level.TicketType<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>> p1, java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> p2, boolean p3) {
   }
   public static void writeModForcedChunks(net.minecraft.nbt.CompoundTag p0, net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker<net.minecraft.core.BlockPos> p1, net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker<java.util.UUID> p2) {
   }
   private static <T extends java.lang.Comparable<? super T>> void writeForcedChunkOwners(java.util.Map<net.minecraft.resources.ResourceLocation, it.unimi.dsi.fastutil.longs.Long2ObjectMap<net.minecraft.nbt.CompoundTag>> p0, net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker<T> p1, java.lang.String p2, int p3, java.util.function.BiConsumer<T, net.minecraft.nbt.ListTag> p4) {
   }
   private static <T extends java.lang.Comparable<? super T>> void writeForcedChunkOwners(java.util.Map<net.minecraft.resources.ResourceLocation, it.unimi.dsi.fastutil.longs.Long2ObjectMap<net.minecraft.nbt.CompoundTag>> p0, java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> p1, java.lang.String p2, int p3, java.util.function.BiConsumer<T, net.minecraft.nbt.ListTag> p4) {
   }
   public static void readModForcedChunks(net.minecraft.nbt.CompoundTag p0, net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker<net.minecraft.core.BlockPos> p1, net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker<java.util.UUID> p2) {
   }
   private static void readBlockForcedChunks(net.minecraft.resources.ResourceLocation p0, long p1, net.minecraft.nbt.CompoundTag p2, java.lang.String p3, java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<net.minecraft.core.BlockPos>, it.unimi.dsi.fastutil.longs.LongSet> p4) {
   }
   private static net.minecraft.core.BlockPos readBlockPos(net.minecraft.nbt.CompoundTag p0) {
      return (net.minecraft.core.BlockPos)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.BlockPos.class, null, ForcedChunkManager.class, "net/neoforged/neoforge/common/world/chunk/ForcedChunkManager", "readBlockPos");
   }
   public static net.minecraft.nbt.CompoundTag writeBlockPos(net.minecraft.core.BlockPos p0) {
      return (net.minecraft.nbt.CompoundTag)dev.neobridge.runtime.LateLink.stub(net.minecraft.nbt.CompoundTag.class, null, ForcedChunkManager.class, "net/neoforged/neoforge/common/world/chunk/ForcedChunkManager", "writeBlockPos");
   }
   private static void readEntityForcedChunks(net.minecraft.resources.ResourceLocation p0, long p1, net.minecraft.nbt.CompoundTag p2, java.lang.String p3, java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<java.util.UUID>, it.unimi.dsi.fastutil.longs.LongSet> p4) {
   }

   static class TicketOwner<T extends java.lang.Comparable<? super T>> implements java.lang.Comparable<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>> {
      private net.minecraft.resources.ResourceLocation id;
      private T owner;
      TicketOwner(net.minecraft.resources.ResourceLocation p0, T p1) {
         this.id = p0;
         this.owner = p1;
      }
      public int compareTo(net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T> p0) {
         return 0;
      }
      public boolean equals(java.lang.Object p0) {
         return false;
      }
      public int hashCode() {
         return 0;
      }
   }

   public static class TicketTracker<T extends java.lang.Comparable<? super T>> {
      java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> chunks;
      java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> tickingChunks;
      public TicketTracker() {
         this.chunks = null;
         this.tickingChunks = null;
      }
      public java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> getChunks() {
         return this.chunks;
      }
      public java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> getTickingChunks() {
         return this.tickingChunks;
      }
      public boolean isEmpty() {
         return false;
      }
      private java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet> getTickets(boolean p0) {
         return (java.util.Map<net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T>, it.unimi.dsi.fastutil.longs.LongSet>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, ForcedChunkManager.TicketTracker.class, "net/neoforged/neoforge/common/world/chunk/ForcedChunkManager$TicketTracker", "getTickets");
      }
      public boolean remove(net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T> p0, long p1, boolean p2) {
         return false;
      }
      private boolean add(net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketOwner<T> p0, long p1, boolean p2) {
         return false;
      }
   }
}
