/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server.command.generation;

public class GenerationTask {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private static final int BATCH_SIZE = 0;
   private static final int QUEUE_THRESHOLD = 0;
   private static final int COARSE_CELL_SIZE = 0;
   private net.minecraft.server.MinecraftServer server;
   private net.minecraft.server.level.ServerChunkCache chunkSource;
   private net.minecraft.server.level.ServerLevel serverLevel;
   private java.util.Iterator<net.minecraft.world.level.ChunkPos> iterator;
   private int x;
   private int z;
   private int radius;
   private int totalCount;
   private java.lang.Object queueLock;
   private java.util.concurrent.atomic.AtomicInteger queuedCount;
   private java.util.concurrent.atomic.AtomicInteger okCount;
   private java.util.concurrent.atomic.AtomicInteger errorCount;
   private java.util.concurrent.atomic.AtomicInteger skippedCount;
   private volatile net.neoforged.neoforge.server.command.generation.GenerationTask.Listener listener;
   private volatile boolean stopped;
   public static final net.minecraft.server.level.TicketType<net.minecraft.world.level.ChunkPos> NEOFORGE_GENERATE_FORCED = null;
   public GenerationTask(net.minecraft.server.level.ServerLevel p0, int p1, int p2, int p3) {
      this.server = null;
      this.chunkSource = null;
      this.serverLevel = p0;
      this.iterator = null;
      this.x = p1;
      this.z = p2;
      this.radius = p3;
      this.totalCount = 0;
      this.queueLock = null;
      this.queuedCount = null;
      this.okCount = null;
      this.errorCount = null;
      this.skippedCount = null;
   }
   public int getOkCount() {
      return 0;
   }
   public int getErrorCount() {
      return 0;
   }
   public int getSkippedCount() {
      return 0;
   }
   public int getTotalCount() {
      return this.totalCount;
   }
   public void run(net.neoforged.neoforge.server.command.generation.GenerationTask.Listener p0) {
   }
   public void stop() {
   }
   private void tryEnqueueTasks() {
   }
   private void enqueueChunks(it.unimi.dsi.fastutil.longs.LongList p0) {
   }
   private void acceptChunkResult(long p0, net.minecraft.server.level.ChunkResult<net.minecraft.world.level.chunk.ChunkAccess> p1) {
   }
   private it.unimi.dsi.fastutil.longs.LongList collectChunks(int p0) {
      return (it.unimi.dsi.fastutil.longs.LongList)dev.neobridge.runtime.LateLink.stub(it.unimi.dsi.fastutil.longs.LongList.class, this, GenerationTask.class, "net/neoforged/neoforge/server/command/generation/GenerationTask", "collectChunks");
   }
   private void acquireChunk(long p0) {
   }
   private void releaseChunk(long p0) {
   }
   private boolean isChunkFullyGenerated(net.minecraft.world.level.ChunkPos p0) {
      return false;
   }

   public interface Listener {
      public abstract void update(int p0, int p1, int p2, int p3);
      public abstract void complete(int p0);
   }
}
