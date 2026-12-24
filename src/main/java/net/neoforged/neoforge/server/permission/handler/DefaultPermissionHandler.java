package net.neoforged.neoforge.server.permission.handler;

public final class DefaultPermissionHandler implements net.neoforged.neoforge.server.permission.handler.IPermissionHandler {
   public static final net.minecraft.resources.ResourceLocation IDENTIFIER = null;
   private java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> registeredNodes;
   private java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> immutableRegisteredNodes;
   public DefaultPermissionHandler(java.util.Collection<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> p0) {
      this.registeredNodes = null;
   }
   public net.minecraft.resources.ResourceLocation getIdentifier() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, DefaultPermissionHandler.class, "net/neoforged/neoforge/server/permission/handler/DefaultPermissionHandler", "getIdentifier");
   }
   public java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> getRegisteredNodes() {
      return this.registeredNodes;
   }
   public <T> T getPermission(net.minecraft.server.level.ServerPlayer p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, DefaultPermissionHandler.class, "net/neoforged/neoforge/server/permission/handler/DefaultPermissionHandler", "getPermission");
   }
   public <T> T getOfflinePermission(java.util.UUID p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, DefaultPermissionHandler.class, "net/neoforged/neoforge/server/permission/handler/DefaultPermissionHandler", "getOfflinePermission");
   }
}
