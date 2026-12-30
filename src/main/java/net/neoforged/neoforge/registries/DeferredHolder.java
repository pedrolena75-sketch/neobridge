package net.neoforged.neoforge.registries;

import com.mojang.datafixers.util.Either;
import dev.neobridge.registry.ExtraRegistries;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Kind;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public class DeferredHolder<R, T extends R> implements Holder<R>, Supplier<T> {
   protected final ResourceKey<R> key;
   private Holder<R> holder;

   protected DeferredHolder(ResourceKey<R> key) {
      this.key = key;
   }

   public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registryKey, ResourceLocation valueName) {
      return create(ResourceKey.create(registryKey, valueName));
   }

   public static <R, T extends R> DeferredHolder<R, T> create(ResourceLocation registryName, ResourceLocation valueName) {
      return create(ResourceKey.createRegistryKey(registryName), valueName);
   }

   public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<R> key) {
      return new DeferredHolder<>(key);
   }

   /** Ja com o valor, para o que nao passa por um registo. */
   public static <R, T extends R> DeferredHolder<R, T> neobridge$of(ResourceKey<R> key, T value) {
      DeferredHolder<R, T> made = new DeferredHolder<>(key);
      made.holder = Holder.direct(value);
      return made;
   }

   // o Holder recebe isto pelo JarPatcher; mods chamam-no tambem em subclasses desta classe
   @SuppressWarnings("unchecked")
   public <D> D getData(net.neoforged.neoforge.registries.datamaps.DataMapType<R, D> type) {
      return (D)dev.neobridge.registry.DataMapLoader.holderData(this, type);
   }

   public T value() {
      this.bind(true);
      return (T)this.holder.value();
   }

   @Override
   public T get() {
      return this.value();
   }

   protected Registry<R> getRegistry() {
      Registry<?> registry = (Registry<?>)BuiltInRegistries.REGISTRY.get(this.key.registry());
      if (registry == null) {
         registry = ExtraRegistries.get(this.key.registry());
      }

      return (Registry<R>)registry;
   }

   protected final void bind(boolean throwOnMissing) {
      if (this.holder == null) {
         Registry<R> registry = this.getRegistry();
         if (registry != null) {
            this.holder = (Holder<R>)registry.getHolder(this.key).orElse(null);
         }

         if (this.holder == null && throwOnMissing) {
            throw new IllegalStateException("Objeto ainda nao registrado: " + this.key);
         }
      }
   }

   public ResourceLocation getId() {
      return this.key.location();
   }

   public ResourceKey<R> getKey() {
      return this.key;
   }

   public Holder<R> getDelegate() {
      this.bind(false);
      return this.holder != null ? this.holder : this;
   }

   public Optional<T> asOptional() {
      return this.isBound() ? Optional.of(this.value()) : Optional.empty();
   }

   public boolean isBound() {
      this.bind(false);
      return this.holder != null && this.holder.isBound();
   }

   /**
    * Daqui para baixo: o que o RegistryObject do Forge tinha e o DeferredHolder nao. Um mod Forge guarda os seus
    * registos em RegistryObject e pergunta-lhes isPresent() antes de usar; como estes metodos nao existiam, a chamada
    * nao encontrava nada e o mod via o objeto como ausente para sempre.
    */
   public boolean isPresent() {
      return this.isBound();
   }

   public Optional<Holder<R>> getHolder() {
      this.bind(false);
      return Optional.ofNullable(this.holder);
   }

   public void ifPresent(java.util.function.Consumer<? super T> consumer) {
      if (this.isBound()) {
         consumer.accept(this.value());
      }
   }

   public <U> Optional<U> map(java.util.function.Function<? super T, ? extends U> mapper) {
      return this.asOptional().map(mapper);
   }

   public Optional<T> filter(java.util.function.Predicate<? super T> predicate) {
      return this.asOptional().filter(predicate);
   }

   public T orElse(T other) {
      return this.isBound() ? this.value() : other;
   }

   public T orElseGet(Supplier<? extends T> other) {
      return this.isBound() ? this.value() : other.get();
   }

   public <X extends Throwable> T orElseThrow(Supplier<? extends X> exception) throws X {
      if (this.isBound()) {
         return this.value();
      } else {
         throw exception.get();
      }
   }

   public Stream<T> stream() {
      return this.isBound() ? Stream.of(this.value()) : Stream.empty();
   }

   /** O lazyMap do Forge: o mapeamento so corre quando alguem pedir o valor. */
   public <U> Supplier<U> lazyMap(java.util.function.Function<? super T, ? extends U> mapper) {
      return () -> mapper.apply(this.value());
   }

   public boolean is(ResourceLocation id) {
      return id.equals(this.key.location());
   }

   public boolean is(ResourceKey<R> resourceKey) {
      return this.key.equals(resourceKey);
   }

   public boolean is(Predicate<ResourceKey<R>> filter) {
      return filter.test(this.key);
   }

   public boolean is(TagKey<R> tag) {
      this.bind(false);
      return this.holder != null && this.holder.is(tag);
   }

   @Deprecated
   public boolean is(Holder<R> other) {
      return other.is(this.key);
   }

   public Stream<TagKey<R>> tags() {
      this.bind(false);
      return this.holder != null ? this.holder.tags() : Stream.empty();
   }

   public Either<ResourceKey<R>, R> unwrap() {
      return Either.left(this.key);
   }

   public Optional<ResourceKey<R>> unwrapKey() {
      return Optional.of(this.key);
   }

   public Kind kind() {
      return Kind.REFERENCE;
   }

   public boolean canSerializeIn(HolderOwner<R> owner) {
      this.bind(false);
      return this.holder != null && this.holder.canSerializeIn(owner);
   }

   @Override
   public boolean equals(Object obj) {
      return this == obj ? true : obj instanceof Holder<?> h && h.kind() == Kind.REFERENCE && h.unwrapKey().equals(Optional.of(this.key));
   }

   @Override
   public int hashCode() {
      return this.key.hashCode();
   }

   @Override
   public String toString() {
      return "DeferredHolder{" + this.key + "}";
   }
}
