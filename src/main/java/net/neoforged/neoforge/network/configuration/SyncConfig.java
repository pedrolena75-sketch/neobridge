package net.neoforged.neoforge.network.configuration;

public final class SyncConfig implements net.neoforged.neoforge.network.configuration.ICustomConfigurationTask {
   private net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener;
   private static final net.minecraft.resources.ResourceLocation ID = null;
   public static net.minecraft.server.network.ConfigurationTask.Type TYPE;
   public SyncConfig(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener p0) {
      this.listener = p0;
   }
   public void run(java.util.function.Consumer<net.minecraft.network.protocol.common.custom.CustomPacketPayload> p0) {
   }
   public net.minecraft.server.network.ConfigurationTask.Type type() {
      return null;
   }
   public final java.lang.String toString() {
      return null;
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener() {
      return null;
   }
}
