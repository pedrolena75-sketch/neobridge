package net.neoforged.neoforge.network.filters;

public class VanillaConnectionNetworkFilter extends net.neoforged.neoforge.network.filters.VanillaPacketFilter {
   private static final org.slf4j.Logger LOGGER = null;
   private net.neoforged.neoforge.network.connection.ConnectionType connectionType;
   public VanillaConnectionNetworkFilter(net.neoforged.neoforge.network.connection.ConnectionType p0) {
      super((java.util.Map<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>>)null);
      this.connectionType = p0;
   }
   public boolean isNecessary(net.minecraft.network.Connection p0) {
      return false;
   }
   private static net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket filterEntityProperties(net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket p0) {
      return null;
   }
   private static net.minecraft.network.protocol.game.ClientboundCommandsPacket filterCommandList(net.minecraft.network.protocol.game.ClientboundCommandsPacket p0) {
      return null;
   }
   private static net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket filterCustomTagTypes(net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket p0) {
      return null;
   }
   private static boolean isVanillaRegistry(net.minecraft.resources.ResourceLocation p0) {
      return false;
   }
}
