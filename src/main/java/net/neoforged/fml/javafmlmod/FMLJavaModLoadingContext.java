/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml.javafmlmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;

/**
 * O contexto do Forge. Os mods recebem-no no construtor da classe @Mod (e guardam-no para depois) ou pedem-no com
 * get(), que so funciona enquanto o mod esta a ser construido.
 */
public class FMLJavaModLoadingContext extends ModLoadingContext {
   private final ModContainer container;

   public FMLJavaModLoadingContext(ModContainer container) {
      this.container = container;
      this.setActiveContainer(container);
   }

   public static FMLJavaModLoadingContext get() {
      ModContainer active = ModLoadingContext.get().neobridge$active();
      if (active == null) {
         throw new IllegalStateException(
            "FMLJavaModLoadingContext.get() fora da construcao do mod: no NeoBridge so funciona dentro do construtor da classe @Mod"
         );
      }

      return new FMLJavaModLoadingContext(active);
   }

   public IEventBus getModEventBus() {
      return this.container.getEventBus();
   }

   @Override
   public FMLModContainer getContainer() {
      return (FMLModContainer)this.container;
   }
}
