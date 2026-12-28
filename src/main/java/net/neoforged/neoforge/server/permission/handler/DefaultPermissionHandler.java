package net.neoforged.neoforge.server.permission.handler;

public final class DefaultPermissionHandler implements net.neoforged.neoforge.server.permission.handler.IPermissionHandler {
   public static final net.minecraft.resources.ResourceLocation IDENTIFIER = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("neoforge", "default_handler");
   private java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> registeredNodes;
   private java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> immutableRegisteredNodes;
   public DefaultPermissionHandler(java.util.Collection<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> p0) {
      this.registeredNodes = new java.util.HashSet<>(p0);
      this.immutableRegisteredNodes = java.util.Collections.unmodifiableSet(this.registeredNodes);
   }
   public net.minecraft.resources.ResourceLocation getIdentifier() {
      return IDENTIFIER;
   }
   public java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> getRegisteredNodes() {
      return this.registeredNodes;
   }
   public <T> T getPermission(net.minecraft.server.level.ServerPlayer p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2) {
      return p1.getDefaultResolver().resolve(p0, p0.getUUID(), p2);
   }
   public <T> T getOfflinePermission(java.util.UUID p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2) {
      return p1.getDefaultResolver().resolve(null, p0, p2);
   }
}
