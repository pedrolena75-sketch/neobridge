package net.neoforged.neoforge.server.permission.handler;

public interface IPermissionHandler {
   public abstract net.minecraft.resources.ResourceLocation getIdentifier();
   public abstract java.util.Set<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> getRegisteredNodes();
   public abstract <T> T getPermission(net.minecraft.server.level.ServerPlayer p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2);
   public abstract <T> T getOfflinePermission(java.util.UUID p0, net.neoforged.neoforge.server.permission.nodes.PermissionNode<T> p1, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... p2);
}
