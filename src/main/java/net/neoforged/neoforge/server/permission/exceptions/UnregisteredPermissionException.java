package net.neoforged.neoforge.server.permission.exceptions;

public class UnregisteredPermissionException extends java.lang.RuntimeException {
   private net.neoforged.neoforge.server.permission.nodes.PermissionNode<?> node;
   public UnregisteredPermissionException(net.neoforged.neoforge.server.permission.nodes.PermissionNode<?> p0) {
      super("PermissionNode '" + (p0 == null ? null : p0.getNodeName()) + "' nao esta registado");
      this.node = p0;
   }
   public net.neoforged.neoforge.server.permission.nodes.PermissionNode<?> getNode() {
      return this.node;
   }
}
