package dev.neobridge.compat;

import java.util.HashMap;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Destino dos redirecionamentos do JarPatcher para metodos estaticos/construtores/interfaces que o NeoForge
 * adiciona a classes vanilla (ver JarPatcher.REDIRECTS).
 */
public final class VanillaStatics {
   private static final ResourceLocation BASE_ATTACK_DAMAGE_ID = ResourceLocation.withDefaultNamespace("base_attack_damage");
   private static final ResourceLocation BASE_ATTACK_SPEED_ID = ResourceLocation.withDefaultNamespace("base_attack_speed");

   private VanillaStatics() {
   }

   public static TagKey<?> blockTag(ResourceLocation name) {
      return TagKey.create(Registries.BLOCK, name);
   }

   public static TagKey<?> itemTag(ResourceLocation name) {
      return TagKey.create(Registries.ITEM, name);
   }

   public static TagKey<?> fluidTag(ResourceLocation name) {
      return TagKey.create(Registries.FLUID, name);
   }

   public static TagKey<?> entityTypeTag(ResourceLocation name) {
      return TagKey.create(Registries.ENTITY_TYPE, name);
   }

   public static TagKey<?> biomeTag(ResourceLocation name) {
      return TagKey.create(Registries.BIOME, name);
   }

   public static ItemAttributeModifiers swordAttributes(Tier tier, float attackDamage, float attackSpeed) {
      return ItemAttributeModifiers.builder()
         .add(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(BASE_ATTACK_DAMAGE_ID, attackDamage + tier.getAttackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         )
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .build();
   }

   // Construtor de 2 argumentos que o NeoForge adiciona; sem DataFixTypes os dados do mod nao passam por DataFixer
   @SuppressWarnings({"unchecked", "rawtypes"})
   public static SavedData.Factory savedDataFactory(Supplier constructor, BiFunction deserializer) {
      return new SavedData.Factory(constructor, deserializer, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static Holder holderOrThrow(Object self, ResourceKey key) {
      HolderLookup.Provider provider;
      if (self instanceof HolderLookup.Provider p) {
         provider = p;
      } else if (self instanceof LevelReader level) {
         provider = level.registryAccess();
      } else {
         throw new IllegalArgumentException("holderOrThrow em " + self.getClass().getName() + " nao e suportado");
      }

      return provider.lookupOrThrow(key.registryKey()).getOrThrow(key);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static java.util.Optional holderLookupHolder(Object self, ResourceKey key) {
      HolderLookup.Provider provider = self instanceof HolderLookup.Provider p ? p : ((LevelReader)self).registryAccess();
      return provider.lookup(key.registryKey()).flatMap(l -> ((HolderLookup.RegistryLookup)l).get(key));
   }

   public static ResourceKey<?> holderKey(Holder<?> holder) {
      return holder.unwrapKey().orElse(null);
   }

   public static int containerContentsSlots(net.minecraft.world.item.component.ItemContainerContents contents) {
      return contents.items.size();
   }

   public static net.minecraft.world.item.ItemStack containerContentsStack(net.minecraft.world.item.component.ItemContainerContents contents, int slot) {
      return slot >= 0 && slot < contents.items.size() ? contents.items.get(slot).copy() : net.minecraft.world.item.ItemStack.EMPTY;
   }

   public static TagKey<Item> dyeTag(net.minecraft.world.item.DyeColor color) {
      return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dyes/" + color.getName()));
   }

   // como no NeoForge: Optional<WithConditions<Recipe>> (o Create codifica receitas geradas em tempo de execucao)
   public static final com.mojang.serialization.Codec<java.util.Optional<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.world.item.crafting.Recipe<?>>>> RECIPE_CONDITIONAL_CODEC = net.neoforged.neoforge.common.conditions.ConditionalOps.createConditionalCodecWithConditions(
      net.minecraft.world.item.crafting.Recipe.CODEC
   );
   public static final net.minecraft.world.phys.AABB AABB_INFINITE = new net.minecraft.world.phys.AABB(
      Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY
   );

   public static final com.mojang.serialization.Codec<java.util.Optional<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.advancements.Advancement>>> ADVANCEMENT_CONDITIONAL_CODEC = net.neoforged.neoforge.common.conditions.ConditionalOps.createConditionalCodecWithConditions(
      net.minecraft.advancements.Advancement.CODEC
   );

   public static com.mojang.serialization.Codec<java.util.Optional<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.advancements.Advancement>>> advancementConditionalCodec() {
      return ADVANCEMENT_CONDITIONAL_CODEC;
   }

   public static com.mojang.serialization.Codec<java.util.Optional<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.world.item.crafting.Recipe<?>>>> recipeConditionalCodec() {
      return RECIPE_CONDITIONAL_CODEC;
   }

   public static net.minecraft.world.phys.AABB aabbInfinite() {
      return AABB_INFINITE;
   }

   // Campos do NeoForge em Level: o NeoBridge nao captura snapshots de blocos.
   public static boolean levelBooleanField(Object level) {
      return false;
   }

   public static void setLevelBooleanField(Object level, boolean value) {
   }

   public static java.util.ArrayList<?> levelSnapshots(Object level) {
      return new java.util.ArrayList<>();
   }

   public static void setLevelSnapshots(Object level, java.util.ArrayList<?> value) {
   }

   public static int itemLifespan(Object itemEntity) {
      return 6000;
   }

   /** lifespan maior que o padrao: o item deixa de expirar. */
   public static void setItemLifespan(Object itemEntity, int lifespan) {
      if (lifespan > 6000 && itemEntity instanceof net.minecraft.world.entity.item.ItemEntity item) {
         item.setUnlimitedLifetime();
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static net.minecraft.commands.synchronization.ArgumentTypeInfo registerArgumentByClass(Class infoClass, net.minecraft.commands.synchronization.ArgumentTypeInfo info) {
      ((java.util.Map)net.minecraft.commands.synchronization.ArgumentTypeInfos.BY_CLASS).put(infoClass, info);
      return info;
   }

   public static Holder<?> holderDelegate(Holder<?> holder) {
      return holder instanceof net.neoforged.neoforge.registries.DeferredHolder<?, ?> deferred ? deferred.getDelegate() : holder;
   }

   public static <E> net.minecraft.core.NonNullList<E> nonNullListCopyOf(java.util.Collection<? extends E> collection) {
      net.minecraft.core.NonNullList<E> list = net.minecraft.core.NonNullList.createWithCapacity(collection.size());
      list.addAll(collection);
      return list;
   }

   // ---- IRegistryExtension: o NeoForge acrescenta-os a todos os registos ----

   @SuppressWarnings("unchecked")
   private static net.minecraft.core.Registry<Object> registry(Object registry) {
      return (net.minecraft.core.Registry<Object>)registry;
   }

   /** Esta mesmo registado? (getResourceKey nao devolve a chave por defeito dos DefaultedRegistry) */
   public static boolean registryContainsValue(Object registry, Object value) {
      return value != null && registry(registry).getResourceKey(value).isPresent();
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static int registryIdOf(Object registry, net.minecraft.resources.ResourceKey<?> key) {
      Object value = registry(registry).get((net.minecraft.resources.ResourceKey)key);
      return value == null ? -1 : registry(registry).getId(value);
   }

   public static int registryIdOf(Object registry, ResourceLocation name) {
      net.minecraft.core.Registry<Object> r = registry(registry);
      return r.containsKey(name) ? r.getId(r.get(name)) : -1;
   }

   /** Sem aliases no vanilla: o nome e o proprio. */
   public static ResourceLocation registryResolve(Object registry, ResourceLocation name) {
      return name;
   }

   public static net.minecraft.resources.ResourceKey<?> registryResolve(Object registry, net.minecraft.resources.ResourceKey<?> key) {
      return key;
   }

   /** O valor por defeito do NeoForge quando o RegistryBuilder nao fixa um maximo. */
   public static int registryMaxId(Object registry) {
      return Integer.MAX_VALUE - 1;
   }

   public static boolean registryDoesSync(Object registry) {
      return true;
   }

   /** O addAlias chamado em cima do proprio registo; o id antigo passa a encontrar o novo (ver RegistryAliases). */
   public static void registryAddAlias(Object registry, ResourceLocation from, ResourceLocation to) {
      if (registry instanceof net.minecraft.core.Registry<?> reg) {
         dev.neobridge.compat.RegistryAliases.add(reg.key().location(), from, to);
      }
   }

   public static net.minecraft.core.particles.BlockParticleOption particleSetPos(net.minecraft.core.particles.BlockParticleOption option, net.minecraft.core.BlockPos pos) {
      return option;
   }

   public static net.minecraft.server.packs.metadata.pack.PackMetadataSection packMetadata(net.minecraft.network.chat.Component description, int packFormat) {
      return new net.minecraft.server.packs.metadata.pack.PackMetadataSection(description, packFormat, java.util.Optional.empty());
   }

   private static volatile int craftingSize = 3;

   /** Lido pelo ShapedRecipeSizeMixin. So aumenta, como no NeoForge. */
   public static void setCraftingSize(int width, int height) {
      craftingSize = Math.max(craftingSize, Math.max(width, height));
   }

   public static int craftingSize() {
      return craftingSize;
   }

   public static void addBrewingRecipe(net.minecraft.world.item.alchemy.PotionBrewing.Builder builder, net.neoforged.neoforge.common.brewing.IBrewingRecipe recipe) {
      dev.neobridge.bridge.BrewingBridge.add(recipe);
   }

   public static java.util.List<net.neoforged.neoforge.common.brewing.IBrewingRecipe> brewingRecipes(net.minecraft.world.item.alchemy.PotionBrewing brewing) {
      return dev.neobridge.bridge.BrewingBridge.recipes();
   }

   public static net.minecraft.world.level.block.state.BlockState axeStrip(net.minecraft.world.level.block.state.BlockState state) {
      net.minecraft.world.level.block.Block stripped = net.minecraft.world.item.AxeItem.STRIPPABLES.get(state.getBlock());
      return stripped == null
         ? null
         : stripped.defaultBlockState()
            .setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, state.getValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS));
   }

   public static boolean emptyContents(
      net.minecraft.world.item.DispensibleContainerItem item,
      net.minecraft.world.entity.player.Player player,
      net.minecraft.world.level.Level level,
      net.minecraft.core.BlockPos pos,
      net.minecraft.world.phys.BlockHitResult hit,
      net.minecraft.world.item.ItemStack container
   ) {
      return item.emptyContents(player, level, pos, hit);
   }

   public static net.minecraft.world.item.DyeColor dyeColorOf(net.minecraft.world.item.ItemStack stack) {
      return stack.getItem() instanceof net.minecraft.world.item.DyeItem dye ? dye.getDyeColor() : null;
   }

   public static java.util.function.UnaryOperator<net.minecraft.network.chat.Style> rarityStyle(net.minecraft.world.item.Rarity rarity) {
      return style -> style.withColor(rarity.color());
   }

   public static java.util.Optional<net.minecraft.sounds.SoundEvent> pickupSound(net.minecraft.world.level.block.BucketPickup pickup, net.minecraft.world.level.block.state.BlockState state) {
      return pickup.getPickupSound();
   }

   public static net.neoforged.neoforge.common.world.AuxiliaryLightManager auxLight(Object level, net.minecraft.core.BlockPos pos) {
      return null;
   }

   public static float compostValue(net.minecraft.world.item.ItemStack stack) {
      return net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.getFloat(stack.getItem());
   }

   public static boolean arrowInfinite(Object arrow, net.minecraft.world.item.ItemStack ammo, net.minecraft.world.item.ItemStack bow, net.minecraft.world.entity.LivingEntity shooter) {
      return false;
   }

   public static void removeFromBlockToItemMap(Object blockItem, java.util.Map<?, ?> map, Item item) {
   }

   public static net.minecraft.world.item.crafting.RecipeType<?> simpleRecipeType(ResourceLocation name) {
      String id = name.toString();
      return new net.minecraft.world.item.crafting.RecipeType<>() {
         @Override
         public String toString() {
            return id;
         }
      };
   }

   private static final ThreadLocal<net.minecraft.world.item.component.Tool> PENDING_TOOL = new ThreadLocal<>();

   /**
    * SwordItem(Tier, Properties, Tool) do NeoForge vira o construtor vanilla de 2 argumentos; o Tool fica guardado e
    * o SwordItemMixin troca o Tool padrao que o construtor vanilla poe nas propriedades.
    */
   /** O nome de uma tarefa de configuracao: no NeoForge e um ResourceLocation, no vanilla e texto. */
   public static String configurationTaskId(net.minecraft.resources.ResourceLocation id) {
      return id.toString();
   }

   public static Item.Properties toolProperties(Item.Properties properties, net.minecraft.world.item.component.Tool tool) {
      PENDING_TOOL.set(tool);
      return properties;
   }

   public static net.minecraft.world.item.component.Tool takePendingTool() {
      net.minecraft.world.item.component.Tool tool = PENDING_TOOL.get();
      PENDING_TOOL.remove();
      return tool;
   }

   /** BlockAndTintGetter.getModelData(pos): ModelData do block entity nessa posicao. */
   public static net.neoforged.neoforge.client.model.data.ModelData blockModelData(net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos) {
      net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
      return be instanceof net.neoforged.neoforge.common.extensions.IBlockEntityExtension ext
         ? ext.getModelData()
         : net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
   }

   /** ServerCommonPacketListenerImpl.getConnection(), adicionado pelo NeoForge. */
   public static net.minecraft.network.Connection connection(net.minecraft.server.network.ServerCommonPacketListenerImpl listener) {
      return listener.connection;
   }

   // ---- CreativeModeTab(Builder) do NeoForge (o JarPatcher troca o super(builder) pelo construtor vanilla) ----

   public static net.minecraft.world.item.CreativeModeTab.Row creativeTabRow(net.minecraft.world.item.CreativeModeTab.Builder b) {
      return b.row;
   }

   public static int creativeTabColumn(net.minecraft.world.item.CreativeModeTab.Builder b) {
      return b.column;
   }

   public static net.minecraft.world.item.CreativeModeTab.Type creativeTabType(net.minecraft.world.item.CreativeModeTab.Builder b) {
      return b.type;
   }

   public static net.minecraft.network.chat.Component creativeTabName(net.minecraft.world.item.CreativeModeTab.Builder b) {
      return b.displayName;
   }

   public static java.util.function.Supplier<net.minecraft.world.item.ItemStack> creativeTabIcon(net.minecraft.world.item.CreativeModeTab.Builder b) {
      return b.iconGenerator;
   }

   public static net.minecraft.world.item.CreativeModeTab.DisplayItemsGenerator creativeTabItems(net.minecraft.world.item.CreativeModeTab.Builder b) {
      return b.displayItemsGenerator;
   }

   /** O que o Builder.build() vanilla copia depois de construir. */
   public static void creativeTabFlags(net.minecraft.world.item.CreativeModeTab tab, net.minecraft.world.item.CreativeModeTab.Builder b) {
      tab.alignedRight = b.alignedRight;
      tab.showTitle = b.showTitle;
      tab.canScroll = b.canScroll;
      tab.backgroundTexture = b.backgroundTexture;
   }

   // ---- outros membros que o NeoForge acrescenta ----

   /** BuiltInPackSource.fromName(fn): um ResourcesSupplier que abre o pack com a funcao. */
   public static net.minecraft.server.packs.repository.Pack.ResourcesSupplier packFromName(
      java.util.function.Function<net.minecraft.server.packs.PackLocationInfo, net.minecraft.server.packs.PackResources> open
   ) {
      return new net.minecraft.server.packs.repository.Pack.ResourcesSupplier() {
         @Override
         public net.minecraft.server.packs.PackResources openPrimary(net.minecraft.server.packs.PackLocationInfo info) {
            return open.apply(info);
         }

         @Override
         public net.minecraft.server.packs.PackResources openFull(
            net.minecraft.server.packs.PackLocationInfo info, net.minecraft.server.packs.repository.Pack.Metadata metadata
         ) {
            return open.apply(info);
         }
      };
   }

   /** IFriendlyByteBufExtension.writeByte(byte) do NeoForge: o writeByte(int) vanilla. */
   public static net.minecraft.network.FriendlyByteBuf writeByte(net.minecraft.network.FriendlyByteBuf self, byte value) {
      return self.writeByte(value);
   }

   /** ResourceLocation.compareNamespaced do NeoForge: por namespace e depois por caminho. */
   public static int compareNamespaced(net.minecraft.resources.ResourceLocation self, net.minecraft.resources.ResourceLocation other) {
      int byNamespace = self.getNamespace().compareTo(other.getNamespace());
      return byNamespace != 0 ? byNamespace : self.getPath().compareTo(other.getPath());
   }

   /** IBlockStateExtension.getAppearance do NeoForge = FabricBlockState.getAppearance da Fabric API (mesma assinatura). */
   public static net.minecraft.world.level.block.state.BlockState appearance(
      net.minecraft.world.level.block.state.BlockState state,
      net.minecraft.world.level.BlockAndTintGetter level,
      net.minecraft.core.BlockPos pos,
      net.minecraft.core.Direction side,
      net.minecraft.world.level.block.state.BlockState queryState,
      net.minecraft.core.BlockPos queryPos
   ) {
      return ((net.fabricmc.fabric.api.block.v1.FabricBlockState)state).getAppearance(level, pos, side, queryState, queryPos);
   }

   /** getContext() dos listeners de reload. */
   public static net.neoforged.neoforge.common.conditions.ICondition.IContext conditionContext(Object listener) {
      return dev.neobridge.bridge.GameEventBridge.conditionContext();
   }

   /** getRegistryLookup() dos listeners de reload. */
   public static net.minecraft.core.HolderLookup.Provider reloadLookup(Object listener) {
      net.minecraft.server.MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      net.minecraft.core.HolderLookup.Provider registries = server != null
         ? server.registryAccess()
         : dev.neobridge.bridge.GameEventBridge.reloadRegistries();
      if (registries == null) {
         registries = net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
      }

      return registries;
   }

   /** SimpleJsonResourceReloadListener.makeConditionalOps(): JSON com condicoes NeoForge e os registos atuais. */
   public static net.neoforged.neoforge.common.conditions.ConditionalOps<com.google.gson.JsonElement> conditionalOps(Object listener) {
      net.minecraft.core.HolderLookup.Provider registries = reloadLookup(listener);
      return new net.neoforged.neoforge.common.conditions.ConditionalOps<>(
         net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, registries),
         dev.neobridge.bridge.GameEventBridge.conditionContext()
      );
   }

   // ---- geracao de dados (nunca corre no jogo; so para os mods carregarem as suas classes de datagen) ----

   public static <T extends net.minecraft.data.DataProvider> T dataAddProvider(net.minecraft.data.DataGenerator generator, boolean run, T provider) {
      generator.getVanillaPack(run).addProvider(output -> provider);
      return provider;
   }

   public static net.minecraft.data.PackOutput dataPackOutput(net.minecraft.data.DataGenerator generator) {
      return generator.vanillaPackOutput;
   }

   public static void recipeAccept(
      net.minecraft.data.recipes.RecipeOutput output,
      ResourceLocation id,
      net.minecraft.world.item.crafting.Recipe<?> recipe,
      net.minecraft.advancements.AdvancementHolder advancement,
      net.neoforged.neoforge.common.conditions.ICondition... conditions
   ) {
      output.accept(id, recipe, advancement);
   }

   public static net.minecraft.data.recipes.RecipeOutput recipeWithConditions(
      net.minecraft.data.recipes.RecipeOutput output, net.neoforged.neoforge.common.conditions.ICondition... conditions
   ) {
      return output;
   }

   @SafeVarargs
   @SuppressWarnings("unchecked")
   public static <T> net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<T> intrinsicAddTags(
      net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<T> appender, net.minecraft.tags.TagKey<T>... tags
   ) {
      for (net.minecraft.tags.TagKey<T> tag : tags) {
         appender.addTag(tag);
      }

      return appender;
   }

   public static net.minecraft.tags.TagBuilder tagBuilder(net.minecraft.data.tags.TagsProvider.TagAppender<?> appender) {
      return appender.builder;
   }

   public static <T> net.minecraft.data.tags.TagsProvider.TagAppender<T> tagAddEntry(
      net.minecraft.data.tags.TagsProvider.TagAppender<T> appender, net.minecraft.tags.TagEntry entry
   ) {
      appender.builder.add(entry);
      return appender;
   }

   public static <T> net.minecraft.data.tags.TagsProvider.TagAppender<T> tagRemove(
      net.minecraft.data.tags.TagsProvider.TagAppender<T> appender, ResourceLocation first, ResourceLocation... rest
   ) {
      // o TagBuilder vanilla nao tem remocoes: so a geracao de dados as usaria
      return appender;
   }

   public static java.util.List<net.minecraft.data.loot.LootTableProvider.SubProviderEntry> lootTables(net.minecraft.data.loot.LootTableProvider provider) {
      return provider.subProviders;
   }

   /** LootTable.addPool do NeoForge: a lista do vanilla e imutavel depois de lida. */
   public static void addPool(net.minecraft.world.level.storage.loot.LootTable table, net.minecraft.world.level.storage.loot.LootPool pool) {
      var pools = new java.util.ArrayList<>(table.pools);
      pools.add(pool);
      table.pools = pools;
   }

   /** Cliente: overload do NeoForge que aceita ItemPropertyFunction sem clamp. */
   public static final class Client {
      public static void addBlockHitEffects(
         net.minecraft.client.particle.ParticleEngine engine, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.BlockHitResult hit
      ) {
         var level = net.minecraft.client.Minecraft.getInstance().level;
         var state = level.getBlockState(pos);
         if (!net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions.of(state).addHitEffects(state, level, hit, engine)) {
            engine.crack(pos, hit.getDirection());
         }
      }

      private Client() {
      }

      public static void registerItemProperty(Item item, ResourceLocation name, net.minecraft.client.renderer.item.ItemPropertyFunction property) {
         net.minecraft.client.renderer.item.ItemProperties.PROPERTIES.computeIfAbsent(item, i -> new HashMap<>()).put(name, property);
      }

      public static net.minecraft.world.level.Level tooltipLevel(Object context) {
         return net.minecraft.client.Minecraft.getInstance().level;
      }
   }

   /**
    * O level() que o NeoForge poe no Item.TooltipContext. O TooltipContext e uma classe comum e os mods chamam-no de
    * codigo comum, por isso o destino nao podia ser o ModelExt, que e so de cliente: num servidor dedicado a primeira
    * vez que um mod pedisse o mundo do tooltip rebentava com NoClassDefFoundError e levava o servidor atras.
    */
   public static net.minecraft.world.level.Level tooltipLevel(Object context) {
      return net.neoforged.fml.loading.FMLEnvironment.dist.isClient() ? VanillaStatics.Client.tooltipLevel(context) : null;
   }

   public static net.minecraft.resources.ResourceLocation getKeyOrNull(net.minecraft.core.Registry<Object> registry, Object value) {
      return registry.getResourceKey(value).map(net.minecraft.resources.ResourceKey::location).orElse(null);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static net.minecraft.core.component.DataComponentMap.Builder componentSet(
      net.minecraft.core.component.DataComponentMap.Builder builder, java.util.function.Supplier type, Object value
   ) {
      return builder.set((net.minecraft.core.component.DataComponentType)type.get(), value);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static Object componentGet(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput input, java.util.function.Supplier type) {
      return input.get((net.minecraft.core.component.DataComponentType)type.get());
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static Object componentGetOrDefault(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput input, java.util.function.Supplier type, Object fallback) {
      return input.getOrDefault((net.minecraft.core.component.DataComponentType)type.get(), fallback);
   }

   public static net.minecraft.world.item.crafting.Ingredient.Value[] ingredientValues(net.minecraft.world.item.crafting.Ingredient ingredient) {
      return ingredient.values;
   }

   public static java.util.Set<net.neoforged.neoforge.common.EffectCure> effectCures(net.minecraft.world.effect.MobEffectInstance instance) {
      return net.neoforged.neoforge.common.EffectCures.DEFAULT_CURES;
   }

   public static java.util.stream.Stream<net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>>> entityTypeTags(
      net.minecraft.world.entity.EntityType<?> type
   ) {
      return type.builtInRegistryHolder().tags();
   }

   /** Uma tarefa de configuracao de um mod acabou: passa-se a seguinte e o jogador acaba de entrar. */
   public static void finishCurrentTask(Object listener, net.minecraft.server.network.ConfigurationTask.Type type) {
      ((net.fabricmc.fabric.api.networking.v1.FabricServerConfigurationNetworkHandler)listener).completeTask(type);
   }

   /** Tempos dos ultimos ticks; o vanilla mede o servidor todo e nao cada dimensao. */
   public static long[] tickTime(net.minecraft.server.MinecraftServer server, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
      return server.getTickTimesNanos();
   }

   public static boolean isAreaLoaded(Object level, net.minecraft.core.BlockPos center, int range) {
      return ((net.minecraft.world.level.LevelReader)level).hasChunksAt(center.offset(-range, -range, -range), center.offset(range, range, range));
   }

   /** Sombra de uma face com normal qualquer, com os pesos das seis faces do vanilla. */
   public static float shade(Object level, float x, float y, float z, boolean shade) {
      return shade ? Math.min(x * x * 0.6F + y * y * ((3.0F + y) / 4.0F) + z * z * 0.8F, 1.0F) : 1.0F;
   }

   public static boolean transformationIsIdentity(com.mojang.math.Transformation transformation) {
      return transformation.equals(com.mojang.math.Transformation.identity());
   }

   public static net.minecraft.core.Direction rotateTransform(com.mojang.math.Transformation transformation, net.minecraft.core.Direction direction) {
      return net.minecraft.core.Direction.rotate(transformation.getMatrix(), direction);
   }

   /**
    * O post do Forge devolve se o evento ficou cancelado; o do NeoForge devolve o proprio evento. Sem isto a chamada do
    * Forge, que e (Event)Z, nao encontrava metodo nenhum (o LateLink recusa um retorno de referencia onde se espera um
    * primitivo) e virava uma chamada ignorada que respondia sempre "nao cancelado": os eventos proprios dos mods Forge,
    * que e como um addon fala com o mod principal, nunca chegavam a ninguem.
    */
   public static boolean postForgeEvent(net.neoforged.bus.api.IEventBus bus, net.neoforged.bus.api.Event event) {
      bus.post(event);
      return event.isCanceled();
   }
}
