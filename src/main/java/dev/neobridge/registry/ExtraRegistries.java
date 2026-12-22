package dev.neobridge.registry;

import com.mojang.serialization.Lifecycle;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public final class ExtraRegistries {
   private static final Map<ResourceLocation, Registry<?>> REGISTRIES = new LinkedHashMap<>();

   private ExtraRegistries() {
   }

   public static synchronized <T> Registry<T> create(ResourceKey<? extends Registry<T>> key) {
      Registry<T> existing = (Registry<T>)REGISTRIES.get(key.location());
      if (existing != null) {
         return existing;
      } else {
         Registry<T> registry = new MappedRegistry(key, Lifecycle.stable());
         REGISTRIES.put(key.location(), registry);
         return registry;
      }
   }

   public static Registry<?> get(ResourceLocation location) {
      return REGISTRIES.get(location);
   }

   public static Collection<Registry<?>> all() {
      return Collections.unmodifiableCollection(REGISTRIES.values());
   }
}
