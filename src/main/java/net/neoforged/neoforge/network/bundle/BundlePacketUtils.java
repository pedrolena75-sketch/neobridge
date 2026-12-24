package net.neoforged.neoforge.network.bundle;

public class BundlePacketUtils {
   private BundlePacketUtils() {
   }
   public static <T extends net.minecraft.network.PacketListener> java.util.List<net.minecraft.network.protocol.Packet<? super T>> flatten(java.lang.Iterable<net.minecraft.network.protocol.Packet<? super T>> p0) {
      return (java.util.List<net.minecraft.network.protocol.Packet<? super T>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, BundlePacketUtils.class, "net/neoforged/neoforge/network/bundle/BundlePacketUtils", "flatten");
   }
}
