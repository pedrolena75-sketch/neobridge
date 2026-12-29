package dev.neobridge.compat.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * No NeoForge o ParticleEngine guarda os providers num {@code Map<ResourceLocation, ...>}; no vanilla e um
 * {@code Int2ObjectMap} pelo id do registo. Mods que leem esse campo (o Ponder do Create, por @Accessor) recebem esta
 * vista, que le e escreve no mapa vanilla.
 */
public interface ParticleProvidersByKey {
   Map<ResourceLocation, ParticleProvider<?>> neobridge$providersByKey();

   final class View extends AbstractMap<ResourceLocation, ParticleProvider<?>> {
      private final Int2ObjectMap<ParticleProvider<?>> byId;
      // tipos que um mod guarda num registo seu (o Visuality): sem numero no registo do jogo
      private final Map<ResourceLocation, ParticleProvider<?>> unregistered = new java.util.HashMap<>();

      public View(Int2ObjectMap<ParticleProvider<?>> byId) {
         this.byId = byId;
      }

      private static int id(Object key) {
         if (key instanceof ResourceLocation location) {
            ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.getValue(location);
            return type == null ? -1 : BuiltInRegistries.PARTICLE_TYPE.getId(type);
         }

         return -1;
      }

      @Override
      public ParticleProvider<?> get(Object key) {
         int id = id(key);
         return id < 0 ? this.unregistered.get(key) : this.byId.get(id);
      }

      @Override
      public boolean containsKey(Object key) {
         int id = id(key);
         return id < 0 ? this.unregistered.containsKey(key) : this.byId.containsKey(id);
      }

      @Override
      public ParticleProvider<?> put(ResourceLocation key, ParticleProvider<?> value) {
         int id = id(key);
         if (id < 0) {
            return this.unregistered.put(key, value);
         }

         return this.byId.put(id, value);
      }

      @Override
      public ParticleProvider<?> remove(Object key) {
         int id = id(key);
         return id < 0 ? this.unregistered.remove(key) : this.byId.remove(id);
      }

      @Override
      public int size() {
         return this.byId.size();
      }

      @Override
      public Set<Entry<ResourceLocation, ParticleProvider<?>>> entrySet() {
         return new AbstractSet<>() {
            @Override
            public Iterator<Entry<ResourceLocation, ParticleProvider<?>>> iterator() {
               Iterator<Int2ObjectMap.Entry<ParticleProvider<?>>> it = View.this.byId.int2ObjectEntrySet().iterator();
               return new Iterator<>() {
                  @Override
                  public boolean hasNext() {
                     return it.hasNext();
                  }

                  @Override
                  public Entry<ResourceLocation, ParticleProvider<?>> next() {
                     Int2ObjectMap.Entry<ParticleProvider<?>> e = it.next();
                     ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.byId(e.getIntKey());
                     return new SimpleEntry<>(type == null ? null : BuiltInRegistries.PARTICLE_TYPE.getKey(type), e.getValue());
                  }

                  @Override
                  public void remove() {
                     it.remove();
                  }
               };
            }

            @Override
            public int size() {
               return View.this.byId.size();
            }
         };
      }
   }
}
