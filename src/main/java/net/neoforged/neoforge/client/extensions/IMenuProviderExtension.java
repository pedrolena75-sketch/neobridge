package net.neoforged.neoforge.client.extensions;

public interface IMenuProviderExtension {
   public default boolean shouldTriggerClientSideContainerClosingOnOpen() {
      return true;
   }

   /** Dados que o proprio MenuProvider manda ao cliente, antes dos de quem abriu o menu. */
   default void writeClientSideData(net.minecraft.world.inventory.AbstractContainerMenu menu, net.minecraft.network.RegistryFriendlyByteBuf buffer) {
   }
}
