package net.neoforged.neoforge.network.payload;

public final class DinnerboneProtocolUtils {
   public static final org.slf4j.Logger LOGGER = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, java.util.Set<net.minecraft.resources.ResourceLocation>> CHANNELS_CODEC = null;
   private DinnerboneProtocolUtils() {
   }
   private static java.util.Set<net.minecraft.resources.ResourceLocation> readChannels(net.minecraft.network.FriendlyByteBuf p0) {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, DinnerboneProtocolUtils.class, "net/neoforged/neoforge/network/payload/DinnerboneProtocolUtils", "readChannels");
   }
   private static void parseAndAddChannel(java.lang.StringBuilder p0, java.util.Set<net.minecraft.resources.ResourceLocation> p1) {
   }
   private static void writeChannels(net.minecraft.network.FriendlyByteBuf p0, java.util.Set<net.minecraft.resources.ResourceLocation> p1) {
   }
}
