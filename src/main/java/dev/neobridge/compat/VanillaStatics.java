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

   // Campos do NeoForge em Level (ver BlockCapture)
   public static boolean levelCapturing(Object level) {
      return dev.neobridge.ext.BlockCapture.of(level).capturing;
   }

   public static void setLevelCapturing(Object level, boolean value) {
      dev.neobridge.ext.BlockCapture.of(level).capturing = value;
   }

   public static boolean levelRestoring(Object level) {
      return dev.neobridge.ext.BlockCapture.of(level).restoring;
   }

   public static void setLevelRestoring(Object level, boolean value) {
      dev.neobridge.ext.BlockCapture.of(level).restoring = value;
   }

   public static java.util.ArrayList<?> levelSnapshots(Object level) {
      return dev.neobridge.ext.BlockCapture.of(level).captured;
   }

   @SuppressWarnings("unchecked")
   public static void setLevelSnapshots(Object level, java.util.ArrayList<?> value) {
      dev.neobridge.ext.BlockCapture.of(level).captured = (java.util.ArrayList<net.neoforged.neoforge.common.util.BlockSnapshot>)value;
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

   public static void addBrewingRecipe(
      net.minecraft.world.item.alchemy.PotionBrewing.Builder builder, net.minecraft.world.item.crafting.Ingredient input,
      net.minecraft.world.item.crafting.Ingredient ingredient, net.minecraft.world.item.ItemStack output
   ) {
      addBrewingRecipe(builder, new net.neoforged.neoforge.common.brewing.BrewingRecipe(input, ingredient, output));
   }

   public static boolean isBrewingInput(net.minecraft.world.item.alchemy.PotionBrewing brewing, net.minecraft.world.item.ItemStack stack) {
      return brewing.isContainer(stack) || dev.neobridge.bridge.BrewingBridge.recipes().stream().anyMatch(r -> r.isInput(stack));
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

   /** O nome de uma tarefa de configuracao: no NeoForge e um ResourceLocation, no vanilla e texto. */
   public static String configurationTaskId(net.minecraft.resources.ResourceLocation id) {
      return id.toString();
   }

   /** BlockAndTintGetter.getModelData(pos): ModelData do block entity nessa posicao. */
   public static net.neoforged.neoforge.client.model.data.ModelData blockModelData(net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos) {
      // pela copia da Fabric API: serve tambem nos fios que redesenham o mundo
      return ((net.fabricmc.fabric.api.blockview.v2.FabricBlockView)level).getBlockEntityRenderData(pos) instanceof net.neoforged.neoforge.client.model.data.ModelData data
         ? data
         : net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
   }

   /** ServerCommonPacketListenerImpl.getConnection(), adicionado pelo NeoForge. */
   private static final ThreadLocal<java.util.ArrayDeque<Object>> CTOR_REST = ThreadLocal.withInitial(java.util.ArrayDeque::new);

   public static net.minecraft.world.level.material.Fluid suppliedFluid(java.util.function.Supplier<?> fluid, net.minecraft.world.item.Item.Properties properties) {
      CTOR_REST.get().push(properties);
      return (net.minecraft.world.level.material.Fluid)fluid.get();
   }

   public static net.minecraft.world.level.material.FlowingFluid suppliedFlowingFluid(java.util.function.Supplier<?> fluid, net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
      CTOR_REST.get().push(properties);
      return (net.minecraft.world.level.material.FlowingFluid)fluid.get();
   }

   public static net.minecraft.world.entity.EntityType<?> suppliedEntityType(java.util.function.Supplier<?> type, java.util.function.Supplier<?> fluid, java.util.function.Supplier<?> sound, net.minecraft.world.item.Item.Properties properties) {
      Object fluidValue = fluid.get();
      Object soundValue = sound.get();
      Object typeValue = type.get();
      CTOR_REST.get().push(properties);
      CTOR_REST.get().push(soundValue);
      CTOR_REST.get().push(fluidValue);
      return (net.minecraft.world.entity.EntityType<?>)typeValue;
   }

   public static net.minecraft.world.level.material.Fluid nextFluid() {
      return (net.minecraft.world.level.material.Fluid)CTOR_REST.get().pop();
   }

   public static net.minecraft.sounds.SoundEvent nextSoundEvent() {
      return (net.minecraft.sounds.SoundEvent)CTOR_REST.get().pop();
   }

   public static net.minecraft.world.item.Item.Properties nextItemProperties() {
      return (net.minecraft.world.item.Item.Properties)CTOR_REST.get().pop();
   }

   public static net.minecraft.world.level.block.state.BlockBehaviour.Properties nextBlockProperties() {
      return (net.minecraft.world.level.block.state.BlockBehaviour.Properties)CTOR_REST.get().pop();
   }

   /** Forge: o aspeto dos aldeoes de um bioma. */
   public static void registerBiomeType(net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> biome, net.minecraft.world.entity.npc.VillagerType type) {
      net.minecraft.world.entity.npc.VillagerType.BY_BIOME.put(biome, type);
   }

   /** Forge: abre outra vez um registo ja fechado. */
   public static void unfreeze(net.minecraft.core.MappedRegistry<?> registry) {
      registry.frozen = false;
      registry.allTags = net.minecraft.core.MappedRegistry.TagSet.unbound();
   }

   public static net.minecraft.network.Connection connection(net.minecraft.server.network.ServerCommonPacketListenerImpl listener) {
      return listener.connection;
   }

   /** O canal do Netty por baixo da ligacao: e onde os mods penduram atributos. */
   public static io.netty.channel.Channel channel(net.minecraft.network.Connection connection) {
      return connection.channel;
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
   public static net.minecraft.server.packs.repository.Pack hiddenPack(net.minecraft.server.packs.repository.Pack pack) {
      net.minecraft.server.packs.repository.Pack hidden = new net.minecraft.server.packs.repository.Pack(pack.location(), pack.resources, pack.metadata, pack.selectionConfig());
      ((dev.neobridge.ext.HiddenPack)hidden).neobridge$hide();
      return hidden;
   }

   public static boolean isHiddenPack(net.minecraft.server.packs.repository.Pack pack) {
      return ((dev.neobridge.ext.HiddenPack)pack).neobridge$hidden();
   }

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

   public static net.minecraft.util.context.ContextKeySet emptyContextKeySet() {
      return new net.minecraft.util.context.ContextKeySet.Builder().build();
   }

   public static net.minecraft.util.context.ContextMap emptyContextMap() {
      return new net.minecraft.util.context.ContextMap.Builder().create(emptyContextKeySet());
   }

   public static net.minecraft.resources.ResourceLocation queriedLootTableId(Object context) {
      net.minecraft.resources.ResourceLocation id = dev.neobridge.loot.GlobalLootModifiers.currentTableId();
      return id == null ? net.neoforged.neoforge.common.loot.LootTableIdCondition.UNKNOWN_LOOT_TABLE : id;
   }

   public static net.minecraft.server.network.CommonListenerCookie listenerCookie(
      com.mojang.authlib.GameProfile profile, int latency, net.minecraft.server.level.ClientInformation info, boolean transferred,
      net.neoforged.neoforge.network.connection.ConnectionType type
   ) {
      return new net.minecraft.server.network.CommonListenerCookie(profile, latency, info, transferred);
   }

   public static boolean shouldRenderFace(
      net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state,
      net.minecraft.world.level.block.state.BlockState neighbor, net.minecraft.core.Direction side
   ) {
      if (((net.neoforged.neoforge.common.extensions.IBlockStateExtension)neighbor).hidesNeighborFace(level, pos.relative(side), state, side.getOpposite())
         && ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)state).supportsExternalFaceHiding()) {
         return false;
      }

      return net.minecraft.world.level.block.Block.shouldRenderFace(state, neighbor, side);
   }

   // shortcut: uma entidade com inventario ganha a um bloco que so tenha IItemHandler; no NeoForge e ao contrario
   public static net.neoforged.neoforge.items.ContainerOrHandler containerOrHandlerAt(
      net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side
   ) {
      net.minecraft.world.Container container = net.minecraft.world.level.block.entity.HopperBlockEntity.getContainerAt(level, pos);
      return new net.neoforged.neoforge.items.ContainerOrHandler(
         container,
         container != null ? null : ((net.neoforged.neoforge.common.extensions.ILevelExtension)level).getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, pos, side)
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
      output.accept(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, id), recipe, advancement);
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

   /** Cliente: overload do NeoForge que aceita ItemPropertyFunction sem clamp. */
   public static final class Client {
      private Client() {
      }

      /** O que o tooltipLevel de fora chama quando corre no cliente. */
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
   public static java.util.Set<net.neoforged.neoforge.common.EffectCure> effectCures(net.minecraft.world.effect.MobEffectInstance instance) {
      return net.neoforged.neoforge.common.EffectCures.DEFAULT_CURES;
   }

   public static java.util.stream.Stream<net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>>> entityTypeTags(
      net.minecraft.world.entity.EntityType<?> type
   ) {
      return type.builtInRegistryHolder().tags();
   }

   public static void addBlockHitEffects(
      net.minecraft.client.particle.ParticleEngine engine, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.BlockHitResult hit
   ) {
      engine.crack(pos, hit.getDirection());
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

   // ---- o que o Forge acrescenta ao jogo ----

   public static <T> java.util.stream.Stream<net.minecraft.tags.TagKey<T>> holderTags(net.minecraft.core.Holder<T> holder) {
      return holder.tags();
   }

   public static void openMenu(
      net.minecraft.server.level.ServerPlayer player, net.minecraft.world.MenuProvider provider, java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> extraData
   ) {
      dev.neobridge.ext.MenuBridge.openMenu(player, provider, extraData);
   }

   public static net.minecraft.world.level.material.FlowingFluid liquidFluid(net.minecraft.world.level.block.LiquidBlock block) {
      return block.fluid;
   }

   public static boolean applyBonemeal(
      net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player
   ) {
      var event = net.neoforged.neoforge.event.EventHooks.fireBonemealEvent(player, level, pos, level.getBlockState(pos), stack);
      return event.isCanceled() ? event.isSuccessful() : net.minecraft.world.item.BoneMealItem.growCrop(stack, level, pos);
   }

   public static net.minecraft.world.level.biome.BiomeGenerationSettings.PlainBuilder biomeGenerationSettings(
      net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder builder
   ) {
      return builder.getGenerationSettings();
   }

   public static net.neoforged.neoforge.registries.DeferredHolder<net.neoforged.neoforge.fluids.FluidType, net.neoforged.neoforge.fluids.FluidType> EMPTY_TYPE() {
      return new FluidTypeRef("empty", net.neoforged.neoforge.common.NeoForgeMod.EMPTY_TYPE);
   }

   public static net.neoforged.neoforge.registries.DeferredHolder<net.neoforged.neoforge.fluids.FluidType, net.neoforged.neoforge.fluids.FluidType> WATER_TYPE() {
      return new FluidTypeRef("water", net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE);
   }

   public static net.neoforged.neoforge.registries.DeferredHolder<net.neoforged.neoforge.fluids.FluidType, net.neoforged.neoforge.fluids.FluidType> LAVA_TYPE() {
      return new FluidTypeRef("lava", net.neoforged.neoforge.common.NeoForgeMod.LAVA_TYPE);
   }

   private static final class FluidTypeRef extends net.neoforged.neoforge.registries.DeferredHolder<net.neoforged.neoforge.fluids.FluidType, net.neoforged.neoforge.fluids.FluidType> {
      private final net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType> type;

      FluidTypeRef(String name, net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType> type) {
         super(net.minecraft.resources.ResourceKey.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES, net.minecraft.resources.ResourceLocation.withDefaultNamespace(name)));
         this.type = type;
      }

      @Override
      public net.neoforged.neoforge.fluids.FluidType value() {
         return this.type.value();
      }

      @Override
      public boolean isBound() {
         return true;
      }
   }

   public static boolean hasChannel(
      net.minecraft.server.network.ServerGamePacketListenerImpl listener, net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<?> type
   ) {
      return net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(listener, type);
   }

   private static final ThreadLocal<Boolean> POWERED_RAIL = new ThreadLocal<>();

   /** O segundo argumento do construtor do PoweredRailBlock no NeoForge: vai ate ao RailMixins$Powered por aqui. */
   public static net.minecraft.world.level.block.state.BlockBehaviour.Properties poweredRail(
      net.minecraft.world.level.block.state.BlockBehaviour.Properties properties, boolean powered
   ) {
      POWERED_RAIL.set(powered);
      return properties;
   }

   public static boolean takePoweredRail() {
      boolean powered = Boolean.TRUE.equals(POWERED_RAIL.get());
      POWERED_RAIL.remove();
      return powered;
   }

   public static java.util.Set<net.minecraft.world.level.block.Block> blockSet(net.minecraft.world.level.block.Block[] blocks) {
      return java.util.Set.of(blocks);
   }

   // ---- metodos estaticos que o NeoForge acrescenta a classes do jogo ----

   public static net.minecraft.world.level.block.state.BlockState shovelPathingState(net.minecraft.world.level.block.state.BlockState state) {
      return net.minecraft.world.item.ShovelItem.FLATTENABLES.get(state.getBlock());
   }

   public static net.minecraft.world.InteractionHand weaponHoldingHand(
      net.minecraft.world.entity.LivingEntity mob, java.util.function.Predicate<net.minecraft.world.item.Item> item
   ) {
      return item.test(mob.getMainHandItem().getItem()) ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
   }

   public static int tagEnchantmentLevel(Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment, net.minecraft.world.item.ItemStack stack) {
      return stack.getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).getLevel(enchantment);
   }

   public static float cropGrowthSpeed(
      net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos
   ) {
      return net.minecraft.world.level.block.CropBlock.getGrowthSpeed(state.getBlock(), level, pos);
   }

   public static boolean hasSpawnPlacement(net.minecraft.world.entity.EntityType<?> type) {
      return net.minecraft.world.entity.SpawnPlacements.DATA_BY_TYPE.containsKey(type);
   }

   public static <E> com.mojang.serialization.Codec<net.minecraft.core.NonNullList<E>> nonNullListCodec(com.mojang.serialization.Codec<E> entry) {
      return entry.listOf().xmap(VanillaStatics::nonNullListCopyOf, java.util.function.Function.identity());
   }

   @SuppressWarnings("unchecked")
   public static <E> com.mojang.serialization.MapCodec<net.minecraft.core.HolderLookup.RegistryLookup<E>> retrieveRegistryLookup(
      net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<? extends E>> key
   ) {
      return net.minecraft.util.ExtraCodecs.retrieveContext(ops -> {
         if (!(ops instanceof net.minecraft.resources.RegistryOps<?> registryOps)) {
            return com.mojang.serialization.DataResult.error(() -> "Not a registry ops");
         }

         return registryOps.lookupProvider.lookup(key).map(info -> info.owner() instanceof net.minecraft.core.HolderLookup.RegistryLookup<?> lookup
            ? com.mojang.serialization.DataResult.success((net.minecraft.core.HolderLookup.RegistryLookup<E>)lookup, info.elementsLifecycle())
            : com.mojang.serialization.DataResult.<net.minecraft.core.HolderLookup.RegistryLookup<E>>error(() -> "Found holder getter but was not a registry lookup for " + key)
         ).orElseGet(() -> com.mojang.serialization.DataResult.error(() -> "Unknown registry: " + key));
      });
   }

   public static java.util.function.Function<io.netty.buffer.ByteBuf, net.minecraft.network.RegistryFriendlyByteBuf> bufferDecorator(
      net.minecraft.core.RegistryAccess registries, net.neoforged.neoforge.network.connection.ConnectionType type
   ) {
      return net.minecraft.network.RegistryFriendlyByteBuf.decorator(registries);
   }

   public static boolean mayBrew(net.minecraft.world.item.alchemy.PotionBrewing brewing, net.minecraft.world.item.ItemStack stack) {
      return isBrewingInput(brewing, stack) || stack.is(net.minecraft.world.item.Items.GLASS_BOTTLE);
   }

   public static java.util.Set<ResourceLocation> vanillaRegistrationOrder() {
      return net.minecraft.core.registries.BuiltInRegistries.REGISTRY.keySet().stream().filter(id -> id.getNamespace().equals("minecraft"))
         .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
   }

   public static net.minecraft.world.phys.Vec3 transformedVec3d(
      net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings settings, net.minecraft.world.phys.Vec3 pos
   ) {
      return net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.transform(
         pos, settings.getMirror(), settings.getRotation(), settings.getRotationPivot()
      );
   }

   public static java.util.List<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo> processBlockInfos(
      net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.core.BlockPos offset, net.minecraft.core.BlockPos pos,
      net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings settings,
      java.util.List<net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo> blocks,
      net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate template
   ) {
      return net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.processBlockInfos(level, offset, pos, settings, blocks);
   }

   private static final ThreadLocal<double[]> GOAL = ThreadLocal.withInitial(() -> new double[3]);

   public static net.minecraft.world.entity.monster.Monster rangedGoal(net.minecraft.world.entity.Mob mob, double speed, int interval, float range) {
      double[] goal = GOAL.get();
      goal[0] = speed;
      goal[1] = interval;
      goal[2] = range;
      return (net.minecraft.world.entity.monster.Monster)mob;
   }

   public static net.minecraft.world.entity.monster.Monster rangedGoal(net.minecraft.world.entity.Mob mob, double speed, float range) {
      return rangedGoal(mob, speed, 0, range);
   }

   public static double goalSpeed() {
      return GOAL.get()[0];
   }

   public static int goalInterval() {
      return (int)GOAL.get()[1];
   }

   public static float goalRange() {
      return (float)GOAL.get()[2];
   }

   /** Marca, por identidade, a espada feita com as propriedades ja prontas (ver JarPatcher.CTOR_ARG_ADAPTERS). */
   public static final net.minecraft.world.item.ToolMaterial READY_SWORD = new net.minecraft.world.item.ToolMaterial(null, 0, 0.0F, 0.0F, 0, null);
   private static final ThreadLocal<net.minecraft.world.item.Item.Properties> SWORD = new ThreadLocal<>();

   public static net.minecraft.world.item.ToolMaterial swordMaterial(net.minecraft.world.item.Item.Properties properties) {
      SWORD.set(properties);
      return READY_SWORD;
   }

   public static float noDamage() {
      return 0.0F;
   }

   public static net.minecraft.world.item.Item.Properties swordProperties() {
      return SWORD.get();
   }
}
