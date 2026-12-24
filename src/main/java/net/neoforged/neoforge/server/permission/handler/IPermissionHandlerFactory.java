package net.neoforged.neoforge.server.permission.handler;

public interface IPermissionHandlerFactory {
   public abstract net.neoforged.neoforge.server.permission.handler.IPermissionHandler create(java.util.Collection<net.neoforged.neoforge.server.permission.nodes.PermissionNode<?>> p0);
}
