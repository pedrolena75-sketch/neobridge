/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.filters;

public class GenericPacketSplitter extends io.netty.handler.codec.MessageToMessageEncoder<net.minecraft.network.protocol.Packet<?>> implements net.neoforged.neoforge.network.filters.DynamicChannelHandler {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private static final net.neoforged.neoforge.network.filters.GenericPacketSplitter.SizeLimits compressedSizeLimits = null;
   private static final net.neoforged.neoforge.network.filters.GenericPacketSplitter.SizeLimits uncompressedSizeLimits = null;
   private static final byte STATE_FIRST = (byte)0;
   private static final byte STATE_LAST = (byte)0;
   public static final java.lang.String CHANNEL_HANDLER_NAME = null;
   private java.util.List<byte[]> receivedBuffers;
   public GenericPacketSplitter() {
      this.receivedBuffers = null;
   }
   private static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent p0) {
   }
   private static void handle(net.neoforged.neoforge.network.payload.SplitPacketPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   protected void encode(io.netty.channel.ChannelHandlerContext p0, net.minecraft.network.protocol.Packet<?> p1, java.util.List<java.lang.Object> p2) {
   }
   private void receivedPacket(net.neoforged.neoforge.network.payload.SplitPacketPayload p0, net.neoforged.neoforge.network.handling.IPayloadContext p1) {
   }
   private static net.minecraft.network.protocol.Packet<?> createPacket(net.minecraft.network.protocol.PacketFlow p0, byte[] p1) {
      return (net.minecraft.network.protocol.Packet<?>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.Packet.class, null, GenericPacketSplitter.class, "net/neoforged/neoforge/network/filters/GenericPacketSplitter", "createPacket");
   }
   public boolean isNecessary(net.minecraft.network.Connection p0) {
      return false;
   }
   public static net.neoforged.neoforge.network.filters.GenericPacketSplitter.RemoteCompatibility getRemoteCompatibility(net.minecraft.network.Connection p0) {
      return (net.neoforged.neoforge.network.filters.GenericPacketSplitter.RemoteCompatibility)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.network.filters.GenericPacketSplitter.RemoteCompatibility.class, null, GenericPacketSplitter.class, "net/neoforged/neoforge/network/filters/GenericPacketSplitter", "getRemoteCompatibility");
   }
   public static boolean isRemoteCompatible(net.minecraft.network.Connection p0) {
      return false;
   }
   public static int determineMaxPayloadSize(int p0) {
      return 0;
   }

   public enum RemoteCompatibility {
      ABSENT, PRESENT;
      private RemoteCompatibility() {
      }
   }

   final static class SizeLimits {
      private int packet;
      private int part;
      public SizeLimits(int p0) {
         this.packet = p0;
         this.part = 0;
      }
      private SizeLimits(int p0, int p1) {
         this.packet = p0;
         this.part = p1;
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, GenericPacketSplitter.SizeLimits.class, "net/neoforged/neoforge/network/filters/GenericPacketSplitter$SizeLimits", "toString");
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.packet, this.part);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof SizeLimits other && java.util.Objects.equals(this.packet, other.packet) && java.util.Objects.equals(this.part, other.part);
      }
      public int packet() {
         return this.packet;
      }
      public int part() {
         return this.part;
      }
   }
}
