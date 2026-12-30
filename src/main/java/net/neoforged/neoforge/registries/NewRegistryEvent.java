/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class NewRegistryEvent extends Event implements IModBusEvent {
   public <T> Registry<T> create(RegistryBuilder<T> builder) {
      return builder.create();
   }

   // Os registros do RegistryBuilder ja sao registrados no Fabric ao serem criados.
   public void register(Registry<?> registry) {
   }

   /** Forge: devolve um fornecedor de IForgeRegistry. */
   public <V> java.util.function.Supplier<IForgeRegistry<V>> neobridge$create(RegistryBuilder<V> builder) {
      return this.create(builder, null);
   }

   public <V> java.util.function.Supplier<IForgeRegistry<V>> create(RegistryBuilder<V> builder, java.util.function.Consumer<IForgeRegistry<V>> onFill) {
      Registry<V> registry = builder.create();
      IForgeRegistry<V> forge = () -> registry;
      if (onFill != null) {
         onFill.accept(forge);
      }

      return () -> forge;
   }
}
