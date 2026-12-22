package net.neoforged.fml.javafmlmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;

/**
 * Como no Forge: e daqui que um mod Forge tira o seu bus de eventos, dentro do construtor. No NeoForge esta classe
 * deixou de existir (o bus chega como argumento do construtor), por isso e o NeoBridge que a traz, apontada ao mod que
 * esta a ser construido neste momento (ModLoadingContext).
 */
public class FMLJavaModLoadingContext {
   private static final FMLJavaModLoadingContext INSTANCE = new FMLJavaModLoadingContext();

   private FMLJavaModLoadingContext() {
   }

   public static FMLJavaModLoadingContext get() {
      return INSTANCE;
   }

   public IEventBus getModEventBus() {
      return this.getContainer().getEventBus();
   }

   public ModContainer getContainer() {
      ModContainer active = ModLoadingContext.get().neobridge$active();
      if (active == null) {
         throw new IllegalStateException(
            "FMLJavaModLoadingContext.get() fora da construcao do mod: no NeoBridge so funciona dentro do construtor da classe @Mod"
         );
      }

      return active;
   }
}
