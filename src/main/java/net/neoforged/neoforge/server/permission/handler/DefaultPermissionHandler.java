package net.neoforged.neoforge.server.permission.handler;

public final class DefaultPermissionHandler implements net.neoforged.neoforge.server.permission.handler.IPermissionHandler {
   public static final net.minecraft.resources.ResourceLocation IDENTIFIER = null;
   private java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> registeredNodes;
   private java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> immutableRegisteredNodes;
   public DefaultPermissionHandler(java.util.Collection<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> p0) {
      this.registeredNodes = null;
   }
   public net.minecraft.resources.ResourceLocation getIdentifier() {
      return null;
   }
   public java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> getRegisteredNodes() {
      return this.registeredNodes;
   }
   public <T> T getPermission(net.minecraft.server.level.ServerPlayer p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2) {
      return null;
   }
   public <T> T getOfflinePermission(java.util.UUID p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2) {
      return null;
   }
}
