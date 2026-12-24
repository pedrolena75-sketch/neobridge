package net.neoforged.fml;

import net.neoforged.bus.api.IEventBus;

/** Ponte: o IBindingsProvider do FML. Implementado pelo NeoForgeBindings. */
public interface IBindingsProvider {
   IEventBus getGameBus();
}
