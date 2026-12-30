package net.neoforged.fml.javafmlmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;

/**
 * Como no Forge: e daqui que um mod Forge tira o seu bus de eventos. Chega como argumento do construtor da classe @Mod
 * (a forma que o Forge 1.21.1 recomenda) ou por {@link #get()}. No NeoForge esta classe deixou de existir, por isso e o
 * NeoBridge que a traz. Cada mod tem a sua, para continuar a servir se ele a guardar.
 */
public class FMLJavaModLoadingContext extends ModLoadingContext {
   public FMLJavaModLoadingContext(ModContainer container) {
      this.setActiveContainer(container);
   }

   public static FMLJavaModLoadingContext get() {
      return new FMLJavaModLoadingContext(ModLoadingContext.get().neobridge$active());
   }

   public IEventBus getModEventBus() {
      return this.getContainer().getEventBus();
   }

   @Override
   public FMLModContainer getContainer() {
      if (this.neobridge$active() == null) {
         throw new IllegalStateException(
            "FMLJavaModLoadingContext.get() fora da construcao do mod: no NeoBridge so funciona dentro do construtor da classe @Mod"
         );
      }

      return (FMLModContainer)this.neobridge$active();
   }
}
