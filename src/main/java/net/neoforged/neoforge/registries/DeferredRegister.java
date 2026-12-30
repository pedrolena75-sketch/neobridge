package net.neoforged.neoforge.registries;

import dev.neobridge.NeoBridge;
import dev.neobridge.registry.ExtraRegistries;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentType.Builder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;

public class DeferredRegister<T> {
   private final ResourceKey<? extends Registry<T>> registryKey;
   private final String namespace;
   private final Map<DeferredHolder<T, ? extends T>, Supplier<? extends T>> entries = new LinkedHashMap<>();
   private boolean registeredToBus;
   private boolean registered;

   protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
      this.registryKey = registryKey;
      this.namespace = namespace;
   }

   /** Como no Forge: DeferredRegister.create(ForgeRegistries.ITEMS, "modid"). */
   public static <T> DeferredRegister<T> create(IForgeRegistry<T> registry, String namespace) {
      return create(registry.neobridge$registry(), namespace);
   }

   public static <T> DeferredRegister<T> create(DeferredRegister.RegistryHolder<T> registry, String namespace) {
      return new DeferredRegister<>(registry.getKey(), namespace);
   }

   /** Do Forge: nao se queixa se o registo nao existir. Aqui nenhum se queixa, so fica um aviso. */
   public static <T> DeferredRegister<T> createOptional(ResourceKey<? extends Registry<T>> key, String namespace) {
      return new DeferredRegister<>(key, namespace);
   }

   public static <T> DeferredRegister<T> createOptional(ResourceLocation registryName, String namespace) {
      return new DeferredRegister<>(ResourceKey.createRegistryKey(registryName), namespace);
   }

   public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
      return new DeferredRegister<>(registry.key(), namespace);
   }

   public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
      return new DeferredRegister<>(key, namespace);
   }

   public static <T> DeferredRegister<T> create(ResourceLocation registryName, String namespace) {
      return new DeferredRegister<>(ResourceKey.createRegistryKey(registryName), namespace);
   }

   public static DeferredRegister.Items createItems(String modid) {
      return new DeferredRegister.Items(modid);
   }

   public static DeferredRegister.Blocks createBlocks(String modid) {
      return new DeferredRegister.Blocks(modid);
   }

   public static DeferredRegister.DataComponents createDataComponents(String modid) {
      return new DeferredRegister.DataComponents(Registries.DATA_COMPONENT_TYPE, modid);
   }

   public static DeferredRegister.DataComponents createDataComponents(ResourceKey<Registry<DataComponentType<?>>> registryKey, String modid) {
      return new DeferredRegister.DataComponents(registryKey, modid);
   }

   public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> sup) {
      return this.register(name, key -> sup.get());
   }

   public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> func) {
      if (this.registered) {
         throw new IllegalStateException("Nao e possivel registrar '" + name + "' depois do RegisterEvent");
      } else {
         ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.namespace, name);
         DeferredHolder<T, I> holder = this.createHolder(this.registryKey, id);
         if (this.entries.putIfAbsent(holder, () -> (T)func.apply(id)) != null) {
            throw new IllegalArgumentException("Entrada duplicada: " + id);
         } else {
            return holder;
         }
      }
   }

   protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation key) {
      return DeferredHolder.create(registryKey, key);
   }

   public void register(IEventBus bus) {
      if (this.registeredToBus) {
         throw new IllegalStateException("DeferredRegister ja foi registrado em um bus");
      } else {
         this.registeredToBus = true;
         // o registro pode ainda nao existir: mods criam os seus no NewRegistryEvent (ex.: draconicevolution:modules),
         // que corre depois dos construtores. So se sabe se faltou no fim (neobridge$reportMissingRegistries).
         ON_BUS.add(this);
         bus.addListener(RegisterEvent.class, this::addEntries);
      }
   }

   private static final java.util.List<DeferredRegister<?>> ON_BUS = new java.util.concurrent.CopyOnWriteArrayList<>();

   /** Chamado pelo NeoBridge depois de todos os RegisterEvent: entradas cujo registro nao existe (nem do jogo, nem de mods). */
   public static void neobridge$reportMissingRegistries() {
      for (DeferredRegister<?> dr : ON_BUS) {
         if (!dr.registered && !dr.entries.isEmpty() && !dev.neobridge.NeoModManager.isDisabled(dr.namespace)) {
            NeoBridge.LOG.warn(
               "DeferredRegister de '{}' para {}: o registro nao existe (nenhum mod o criou), {} entrada(s) ficam por registrar",
               dr.namespace,
               dr.registryKey.location(),
               dr.entries.size()
            );
         }
      }
   }

   private void addEntries(RegisterEvent event) {
      if (event.getRegistryKey().equals(this.registryKey)) {
         this.registered = true;
         Registry<T> registry = event.getRegistry(this.registryKey);

         for (Entry<DeferredHolder<T, ? extends T>, Supplier<? extends T>> e : this.entries.entrySet()) {
            Registry.register(registry, e.getKey().getId(), e.getValue().get());
         }
      }
   }

   public TagKey<T> createTagKey(String path) {
      return this.createTagKey(ResourceLocation.fromNamespaceAndPath(this.namespace, path));
   }

   public TagKey<T> createTagKey(ResourceLocation location) {
      return TagKey.create(this.registryKey, location);
   }

   /**
    * O id antigo passa a apontar para o novo. E assim que um mod muda o nome de um bloco ou de um item sem que os
    * mundos ja gravados percam o que la esta; era um metodo vazio, e o jogador perdia tudo o que tivesse o id antigo.
    */
   public void addAlias(ResourceLocation from, ResourceLocation to) {
      dev.neobridge.compat.RegistryAliases.add(this.registryKey.location(), from, to);
   }

   /**
    * O makeRegistry do Forge e do NeoForge, que nao existia: e assim que um mod cria um registo so dele (os tipos de
    * maquina do Create, por exemplo). Sem isto a chamada nao encontrava metodo nenhum e o mod ficava sem o registo,
    * rebentando na primeira vez que lhe tocasse. Sao varias formas porque a assinatura mudou entre versoes.
    */
   @SuppressWarnings("unchecked")
   public DeferredRegister.RegistryHolder<T> makeRegistry(Supplier<RegistryBuilder<T>> sup) {
      return new DeferredRegister.RegistryHolder<>((ResourceKey<? extends Registry<T>>)this.registryKey, sup.get().create());
   }

   public Supplier<IForgeRegistry<T>> makeRegistry(Class<T> type, Supplier<RegistryBuilder<T>> sup) {
      return this.makeRegistry(sup);
   }

   public Registry<T> makeRegistry(java.util.function.Consumer<RegistryBuilder<T>> consumer) {
      RegistryBuilder<T> builder = new RegistryBuilder<>(this.registryKey);
      consumer.accept(builder);
      return builder.create();
   }

   public Registry<T> makeRegistry(java.util.function.UnaryOperator<RegistryBuilder<T>> op) {
      return op.apply(new RegistryBuilder<>(this.registryKey)).create();
   }

   public Supplier<Registry<T>> getRegistry() {
      return () -> {
         Registry<?> registry = (Registry<?>)BuiltInRegistries.REGISTRY.get(this.registryKey.location());
         return (Registry<T>)(registry != null ? registry : ExtraRegistries.get(this.registryKey.location()));
      };
   }

   public Collection<DeferredHolder<T, ? extends T>> getEntries() {
      return Collections.unmodifiableSet(this.entries.keySet());
   }

   public ResourceKey<? extends Registry<T>> getRegistryKey() {
      return this.registryKey;
   }

   public ResourceLocation getRegistryName() {
      return this.registryKey.location();
   }

   public String getNamespace() {
      return this.namespace;
   }

   /** Um registo que o mod criou, visto a maneira do Forge. */
   public static final class RegistryHolder<V> implements Supplier<IForgeRegistry<V>> {
      private final ResourceKey<? extends Registry<V>> key;
      private final Registry<V> registry;

      RegistryHolder(ResourceKey<? extends Registry<V>> key, Registry<V> registry) {
         this.key = key;
         this.registry = registry;
      }

      public ResourceKey<? extends Registry<V>> getKey() {
         return this.key;
      }

      @Override
      public IForgeRegistry<V> get() {
         return () -> this.registry;
      }
   }

   public static class Blocks extends DeferredRegister<Block> {
      protected Blocks(String namespace) {
         super(Registries.BLOCK, namespace);
      }

      public <B extends Block> DeferredBlock<B> register(String name, Function<ResourceLocation, ? extends B> func) {
         return (DeferredBlock<B>)super.<B>register(name, func);
      }

      public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> sup) {
         return this.register(name, key -> sup.get());
      }

      protected <I extends Block> DeferredBlock<I> createHolder(ResourceKey<? extends Registry<Block>> registryKey, ResourceLocation key) {
         return DeferredBlock.createBlock(ResourceKey.create(registryKey, key));
      }

      public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<Properties, ? extends B> func, Properties props) {
         return this.register(name, () -> func.apply(props));
      }

      public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<Properties, ? extends B> func) {
         return this.registerBlock(name, func, Properties.of());
      }

      public DeferredBlock<Block> registerSimpleBlock(String name, Properties props) {
         return this.registerBlock(name, Block::new, props);
      }

      public DeferredBlock<Block> registerSimpleBlock(String name) {
         return this.registerSimpleBlock(name, Properties.of());
      }
   }

   public static class DataComponents extends DeferredRegister<DataComponentType<?>> {
      protected DataComponents(ResourceKey<? extends Registry<DataComponentType<?>>> registryKey, String namespace) {
         super(registryKey, namespace);
      }

      public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(String name, UnaryOperator<Builder<D>> builder) {
         return this.register(name, () -> builder.apply(DataComponentType.builder()).build());
      }
   }

   public static class Items extends DeferredRegister<Item> {
      protected Items(String namespace) {
         super(Registries.ITEM, namespace);
      }

      public <I extends Item> DeferredItem<I> register(String name, Function<ResourceLocation, ? extends I> func) {
         return (DeferredItem<I>)super.<I>register(name, func);
      }

      public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
         return this.register(name, key -> sup.get());
      }

      protected <I extends Item> DeferredItem<I> createHolder(ResourceKey<? extends Registry<Item>> registryKey, ResourceLocation key) {
         return DeferredItem.createItem(ResourceKey.create(registryKey, key));
      }

      public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, net.minecraft.world.item.Item.Properties properties) {
         return this.register(name, key -> new BlockItem(block.get(), properties));
      }

      public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
         return this.registerSimpleBlockItem(name, block, new net.minecraft.world.item.Item.Properties());
      }

      public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block, net.minecraft.world.item.Item.Properties properties) {
         return this.registerSimpleBlockItem(((ResourceKey)block.unwrapKey().orElseThrow()).location().getPath(), block::value, properties);
      }

      public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block) {
         return this.registerSimpleBlockItem(block, new net.minecraft.world.item.Item.Properties());
      }

      public <I extends Item> DeferredItem<I> registerItem(
         String name, Function<net.minecraft.world.item.Item.Properties, ? extends I> func, net.minecraft.world.item.Item.Properties props
      ) {
         return this.register(name, () -> func.apply(props));
      }

      public <I extends Item> DeferredItem<I> registerItem(String name, Function<net.minecraft.world.item.Item.Properties, ? extends I> func) {
         return this.registerItem(name, func, new net.minecraft.world.item.Item.Properties());
      }

      public DeferredItem<Item> registerSimpleItem(String name, net.minecraft.world.item.Item.Properties props) {
         return this.registerItem(name, Item::new, props);
      }

      public DeferredItem<Item> registerSimpleItem(String name) {
         return this.registerItem(name, Item::new, new net.minecraft.world.item.Item.Properties());
      }
   }
}
