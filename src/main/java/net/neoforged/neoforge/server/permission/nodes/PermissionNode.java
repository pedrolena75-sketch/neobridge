package net.neoforged.neoforge.server.permission.nodes;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class PermissionNode<T> {
   private final String nodeName;
   private final PermissionType<T> type;
   private final PermissionNode.PermissionResolver<T> defaultResolver;
   private final PermissionDynamicContextKey<?>[] dynamics;
   private Component readableName;
   private Component description;

   public PermissionNode(
      ResourceLocation nodeName, PermissionType<T> type, PermissionNode.PermissionResolver<T> defaultResolver, PermissionDynamicContextKey<?>... dynamics
   ) {
      this(nodeName.getNamespace(), nodeName.getPath(), type, defaultResolver, dynamics);
   }

   public PermissionNode(
      String modID, String nodeName, PermissionType<T> type, PermissionNode.PermissionResolver<T> defaultResolver, PermissionDynamicContextKey<?>... dynamics
   ) {
      this.nodeName = modID + "." + nodeName;
      this.type = type;
      this.defaultResolver = defaultResolver;
      this.dynamics = dynamics;
   }

   public PermissionNode<T> setInformation(Component readableName, Component description) {
      this.readableName = readableName;
      this.description = description;
      return this;
   }

   public String getNodeName() {
      return this.nodeName;
   }

   public PermissionType<T> getType() {
      return this.type;
   }

   public PermissionDynamicContextKey<?>[] getDynamics() {
      return this.dynamics;
   }

   public PermissionNode.PermissionResolver<T> getDefaultResolver() {
      return this.defaultResolver;
   }

   public Component getReadableName() {
      return this.readableName;
   }

   public Component getDescription() {
      return this.description;
   }

   @Override
   public String toString() {
      return "PermissionNode[" + this.nodeName + "]";
   }

   @FunctionalInterface
   public interface PermissionResolver<T> {
      T resolve(ServerPlayer player, UUID playerUUID, PermissionDynamicContext<?>... context);
   }
}
