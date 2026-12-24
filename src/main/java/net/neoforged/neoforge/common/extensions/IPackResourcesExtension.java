package net.neoforged.neoforge.common.extensions;

public interface IPackResourcesExtension {
   public default boolean isHidden() {
      return false;
   }
}
