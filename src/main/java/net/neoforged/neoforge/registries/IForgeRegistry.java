package net.neoforged.neoforge.registries;

import java.util.Collection;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/**
 * O registo do Forge (ForgeRegistries.ITEMS e companhia). No NeoForge os mods usam os registos do proprio jogo; aqui
 * esta interface e so uma vista sobre esse registo, com os metodos que os mods Forge chamam.
 */
@FunctionalInterface
public interface IForgeRegistry<V> extends Iterable<V> {
   /** O registo do jogo por tras desta vista. */
   Registry<V> neobridge$registry();

   default ResourceKey<? extends Registry<V>> getRegistryKey() {
      return this.neobridge$registry().key();
   }

   default ResourceLocation getRegistryName() {
      return this.neobridge$registry().key().location();
   }

   default V getValue(ResourceLocation key) {
      return (V)dev.neobridge.runtime.LateLink.stub(Object.class, this, IForgeRegistry.class, "net/neoforged/neoforge/registries/IForgeRegistry", "getValue");
   }

   default ResourceLocation getKey(V value) {
      return this.neobridge$registry().getKey(value);
   }

   default boolean containsKey(ResourceLocation key) {
      return this.neobridge$registry().containsKey(key);
   }

   default boolean containsValue(V value) {
      return this.neobridge$registry().getKey(value) != null;
   }

   default Collection<V> getValues() {
      return this.neobridge$registry().stream().toList();
   }

   default Set<ResourceLocation> getKeys() {
      return this.neobridge$registry().keySet();
   }

   default Optional<Holder.Reference<V>> getDelegate(ResourceLocation key) {
      return (Optional<Holder.Reference<V>>)dev.neobridge.runtime.LateLink.stub(Optional.class, this, IForgeRegistry.class, "net/neoforged/neoforge/registries/IForgeRegistry", "getDelegate");
   }

   default Optional<Holder.Reference<V>> getHolder(ResourceLocation key) {
      return (Optional<Holder.Reference<V>>)dev.neobridge.runtime.LateLink.stub(Optional.class, this, IForgeRegistry.class, "net/neoforged/neoforge/registries/IForgeRegistry", "getHolder");
   }

   default Optional<Holder.Reference<V>> getHolder(ResourceKey<V> key) {
      return (Optional<Holder.Reference<V>>)dev.neobridge.runtime.LateLink.stub(Optional.class, this, IForgeRegistry.class, "net/neoforged/neoforge/registries/IForgeRegistry", "getHolder");
   }

   default Iterable<Holder<V>> getTag(TagKey<V> tag) {
      return (Iterable<Holder<V>>)dev.neobridge.runtime.LateLink.stub(Iterable.class, this, IForgeRegistry.class, "net/neoforged/neoforge/registries/IForgeRegistry", "getTag");
   }

   /**
    * O register em cima do proprio registo, como se fazia no Forge antigo. Se o registo ja estiver fechado o jogo
    * recusa, tal como recusaria no NeoForge: um mod nao pode registar coisas a meio da partida.
    */
   default void register(ResourceLocation key, V value) {
      Registry.register(this.neobridge$registry(), key, value);
   }

   default void register(String key, V value) {
      this.register(ResourceLocation.parse(key), value);
   }

   default com.mojang.serialization.Codec<V> getCodec() {
      return this.neobridge$registry().byNameCodec();
   }

   /** So os registos com valor por omissao (blocos, itens) tem um; nos outros o Forge tambem devolve nada. */
   default ResourceLocation getDefaultKey() {
      return this.neobridge$registry() instanceof net.minecraft.core.DefaultedRegistry<V> defaulted ? defaulted.getDefaultKey() : null;
   }

   default boolean isEmpty() {
      return this.neobridge$registry().size() == 0;
   }

   @Override
   default Iterator<V> iterator() {
      return this.neobridge$registry().iterator();
   }
}
