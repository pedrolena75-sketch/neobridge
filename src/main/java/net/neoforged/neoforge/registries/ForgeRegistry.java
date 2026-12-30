package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;

/** O registo do Forge como classe. So a vista: tudo o que faz vem do IForgeRegistry. */
public class ForgeRegistry<V> implements IForgeRegistry<V> {
   private final Registry<V> registry;

   ForgeRegistry(Registry<V> registry) {
      this.registry = registry;
   }

   @Override
   public Registry<V> neobridge$registry() {
      return this.registry;
   }
}
