package net.neoforged.neoforge.client.extensions;

public interface IMenuProviderExtension {
   public default boolean shouldTriggerClientSideContainerClosingOnOpen() {
      return false;
   }
}
