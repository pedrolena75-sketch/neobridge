package net.neoforged.neoforge.event.level;

public abstract class ChunkWatchEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.server.level.ServerLevel level;
   private net.minecraft.server.level.ServerPlayer player;
   private net.minecraft.world.level.ChunkPos pos;
   public ChunkWatchEvent(net.minecraft.server.level.ServerPlayer p0, net.minecraft.world.level.ChunkPos p1, net.minecraft.server.level.ServerLevel p2) {
      this.level = p2;
      this.player = p0;
      this.pos = p1;
   }
   public net.minecraft.server.level.ServerPlayer getPlayer() {
      return this.player;
   }
   public net.minecraft.world.level.ChunkPos getPos() {
      return this.pos;
   }
   public net.minecraft.server.level.ServerLevel getLevel() {
      return this.level;
   }

   public static class Sent extends net.neoforged.neoforge.event.level.ChunkWatchEvent {
      private net.minecraft.world.level.chunk.LevelChunk chunk;
      public Sent(net.minecraft.server.level.ServerPlayer p0, net.minecraft.world.level.chunk.LevelChunk p1, net.minecraft.server.level.ServerLevel p2) {
         super((net.minecraft.server.level.ServerPlayer)null, (net.minecraft.world.level.ChunkPos)null, (net.minecraft.server.level.ServerLevel)null);
         this.chunk = p1;
      }
      public net.minecraft.world.level.chunk.LevelChunk getChunk() {
         return this.chunk;
      }
   }

   public static class UnWatch extends net.neoforged.neoforge.event.level.ChunkWatchEvent {
      public UnWatch(net.minecraft.server.level.ServerPlayer p0, net.minecraft.world.level.ChunkPos p1, net.minecraft.server.level.ServerLevel p2) {
         super((net.minecraft.server.level.ServerPlayer)null, (net.minecraft.world.level.ChunkPos)null, (net.minecraft.server.level.ServerLevel)null);
      }
   }

   public static class Watch extends net.neoforged.neoforge.event.level.ChunkWatchEvent {
      private net.minecraft.world.level.chunk.LevelChunk chunk;
      public Watch(net.minecraft.server.level.ServerPlayer p0, net.minecraft.world.level.chunk.LevelChunk p1, net.minecraft.server.level.ServerLevel p2) {
         super((net.minecraft.server.level.ServerPlayer)null, (net.minecraft.world.level.ChunkPos)null, (net.minecraft.server.level.ServerLevel)null);
         this.chunk = p1;
      }
      public net.minecraft.world.level.chunk.LevelChunk getChunk() {
         return this.chunk;
      }
   }
}
