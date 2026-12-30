/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.javafmlmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;

/** Todos os contentores do NeoBridge sao FMLModContainer, como os mods Java no NeoForge. */
public class FMLModContainer extends ModContainer {
   /** As classes @Mod: ha mods que leem este campo pelo nome (InvMove). */
   private final java.util.List<Class<?>> modClasses = new java.util.ArrayList<>();

   private Object mod;

   /** O objeto @Mod, que os mods Forge pedem a ModList. */
   @Override
   public Object neobridge$mod() {
      return this.mod;
   }

   @Override
   public void neobridge$mod(Object mod) {
      this.mod = this.mod == null ? mod : this.mod;
   }

   public void neobridge$addModClass(Class<?> modClass) {
      this.modClasses.add(modClass);
   }

   public FMLModContainer(String modId, String displayName, String version, String description, IEventBus eventBus) {
      super(modId, displayName, version, description, eventBus);
   }

   @Override
   public IEventBus getEventBus() {
      return super.getEventBus();
   }
}
