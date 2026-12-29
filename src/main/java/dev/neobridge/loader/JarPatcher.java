package dev.neobridge.loader;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

public final class JarPatcher {
   private static final String COMPAT = "dev/neobridge/compat/CreativeTabCompat";
   private static final String TAB = "net/minecraft/world/item/CreativeModeTab";
   private static final String BUILDER = "net/minecraft/world/item/CreativeModeTab$Builder";
   private static final String BUILDER_DESC = "Lnet/minecraft/world/item/CreativeModeTab$Builder;";
   private static final String KEY_COMPAT = "dev/neobridge/compat/KeyMappingCompat";
   private static final String KEY_MAPPING = "net/minecraft/client/KeyMapping";
   private static final String CTX = "Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;";
   private static final String MOD = "Lnet/neoforged/neoforge/client/settings/KeyModifier;";
   private static final String KEY = "Lcom/mojang/blaze3d/platform/InputConstants$Key;";
   private static final String TYPE = "Lcom/mojang/blaze3d/platform/InputConstants$Type;";
   static final Map<JarPatcher.Target, JarPatcher.Target> CONSTRUCTOR_REDIRECTS = Map.of(
      new JarPatcher.Target(
         "net/minecraft/client/KeyMapping",
         "<init>",
         "(Ljava/lang/String;Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V"
      ),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "create", null),
      new JarPatcher.Target(
         "net/minecraft/client/KeyMapping",
         "<init>",
         "(Ljava/lang/String;Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;Lcom/mojang/blaze3d/platform/InputConstants$Key;Ljava/lang/String;)V"
      ),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "create", null),
      new JarPatcher.Target(
         "net/minecraft/client/KeyMapping",
         "<init>",
         "(Ljava/lang/String;Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;Lnet/neoforged/neoforge/client/settings/KeyModifier;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V"
      ),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "create", null),
      new JarPatcher.Target(
         "net/minecraft/client/KeyMapping",
         "<init>",
         "(Ljava/lang/String;Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;Lnet/neoforged/neoforge/client/settings/KeyModifier;Lcom/mojang/blaze3d/platform/InputConstants$Key;Ljava/lang/String;)V"
      ),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "create", null),
      new JarPatcher.Target("net/minecraft/world/level/saveddata/SavedData$Factory", "<init>", "(Ljava/util/function/Supplier;Ljava/util/function/BiFunction;)V"),
      new JarPatcher.Target("dev/neobridge/compat/VanillaStatics", "savedDataFactory", null),
      new JarPatcher.Target(
         "net/minecraft/client/renderer/block/model/BakedQuad",
         "<init>",
         "([IILnet/minecraft/core/Direction;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;ZZ)V"
      ),
      new JarPatcher.Target("dev/neobridge/compat/client/ModelExt", "newBakedQuad", null),
      new JarPatcher.Target(
         "net/minecraft/client/renderer/ShaderInstance",
         "<init>",
         "(Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/VertexFormat;)V"
      ),
      new JarPatcher.Target("dev/neobridge/compat/client/ModelExt", "newShader", null),
      new JarPatcher.Target("net/minecraft/server/packs/metadata/pack/PackMetadataSection", "<init>", "(Lnet/minecraft/network/chat/Component;I)V"),
      new JarPatcher.Target("dev/neobridge/compat/VanillaStatics", "packMetadata", null)
   );
   static final Map<JarPatcher.Target, JarPatcher.Target> KEY_MAPPING_REDIRECTS = Map.of(
      new JarPatcher.Target("net/minecraft/client/KeyMapping", "isActiveAndMatches", "(Lcom/mojang/blaze3d/platform/InputConstants$Key;)Z"),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "isActiveAndMatches", null),
      new JarPatcher.Target("net/minecraft/client/KeyMapping", "getKeyConflictContext", "()Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;"),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "getKeyConflictContext", null),
      new JarPatcher.Target("net/minecraft/client/KeyMapping", "setKeyConflictContext", "(Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;)V"),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "setKeyConflictContext", null),
      new JarPatcher.Target("net/minecraft/client/KeyMapping", "getKeyModifier", "()Lnet/neoforged/neoforge/client/settings/KeyModifier;"),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "getKeyModifier", null),
      new JarPatcher.Target("net/minecraft/client/KeyMapping", "getDefaultKeyModifier", "()Lnet/neoforged/neoforge/client/settings/KeyModifier;"),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "getDefaultKeyModifier", null),
      new JarPatcher.Target("net/minecraft/client/KeyMapping", "getKey", "()Lcom/mojang/blaze3d/platform/InputConstants$Key;"),
      new JarPatcher.Target("dev/neobridge/compat/KeyMappingCompat", "getKey", null)
   );
   static final Map<JarPatcher.Target, JarPatcher.Target> REDIRECTS = merge(
      KEY_MAPPING_REDIRECTS,
      Map.of(
         new JarPatcher.Target("net/minecraft/world/item/CreativeModeTab", "builder", "()Lnet/minecraft/world/item/CreativeModeTab$Builder;"),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "builder", "()Lnet/minecraft/world/item/CreativeModeTab$Builder;"),
         new JarPatcher.Target(
            "net/minecraft/world/item/CreativeModeTab$Builder",
            "withTabsBefore",
            "([Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/item/CreativeModeTab$Builder;"
         ),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "withTabsBefore", null),
         new JarPatcher.Target(
            "net/minecraft/world/item/CreativeModeTab$Builder",
            "withTabsAfter",
            "([Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/item/CreativeModeTab$Builder;"
         ),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "withTabsAfter", null),
         new JarPatcher.Target("net/minecraft/world/item/CreativeModeTab$Builder", "withSearchBar", "()Lnet/minecraft/world/item/CreativeModeTab$Builder;"),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "withSearchBar", null),
         new JarPatcher.Target("net/minecraft/world/item/CreativeModeTab$Builder", "withSearchBar", "(I)Lnet/minecraft/world/item/CreativeModeTab$Builder;"),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "withSearchBar", null),
         new JarPatcher.Target(
            "net/minecraft/world/item/CreativeModeTab$Builder",
            "withBackgroundLocation",
            "(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/world/item/CreativeModeTab$Builder;"
         ),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "withBackgroundLocation", null),
         new JarPatcher.Target("net/minecraft/world/item/CreativeModeTab$Builder", "withLabelColor", "(I)Lnet/minecraft/world/item/CreativeModeTab$Builder;"),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "withLabelColor", null),
         new JarPatcher.Target("net/minecraft/world/item/CreativeModeTab$Builder", "withSlotColor", "(I)Lnet/minecraft/world/item/CreativeModeTab$Builder;"),
         new JarPatcher.Target("dev/neobridge/compat/CreativeTabCompat", "withSlotColor", null)
      ),
      vanillaExtensions()
   );
   private static final String STATICS = "dev/neobridge/compat/VanillaStatics";

   /**
    * Metodos que o NeoForge adiciona a classes/interfaces vanilla e que nao podem ser injetados por mixin de interface
    * (estaticos, ou chamados atraves de uma interface vanilla). Os metodos de instancia em classes ficam em
    * dev.neobridge.mixin.ext.
    */
   private static Map<JarPatcher.Target, JarPatcher.Target> vanillaExtensions() {
      Map<JarPatcher.Target, JarPatcher.Target> m = new HashMap<>();
      String rl = "(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/tags/TagKey;";
      m.put(new JarPatcher.Target("net/minecraft/tags/BlockTags", "create", rl), new JarPatcher.Target(STATICS, "blockTag", null));
      m.put(new JarPatcher.Target("net/minecraft/tags/ItemTags", "create", rl), new JarPatcher.Target(STATICS, "itemTag", null));
      m.put(new JarPatcher.Target("net/minecraft/tags/FluidTags", "create", rl), new JarPatcher.Target(STATICS, "fluidTag", null));
      m.put(new JarPatcher.Target("net/minecraft/tags/EntityTypeTags", "create", rl), new JarPatcher.Target(STATICS, "entityTypeTag", null));
      m.put(new JarPatcher.Target("net/minecraft/tags/BiomeTags", "create", rl), new JarPatcher.Target(STATICS, "biomeTag", null));
      m.put(
         new JarPatcher.Target(
            "net/minecraft/world/item/SwordItem", "createAttributes", "(Lnet/minecraft/world/item/Tier;FF)Lnet/minecraft/world/item/component/ItemAttributeModifiers;"
         ),
         new JarPatcher.Target(STATICS, "swordAttributes", null)
      );
      m.put(
         new JarPatcher.Target(
            "net/minecraft/client/renderer/item/ItemProperties",
            "register",
            "(Lnet/minecraft/world/item/Item;Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/item/ItemPropertyFunction;)V"
         ),
         new JarPatcher.Target(STATICS + "$Client", "registerItemProperty", null)
      );

      String holderOrThrow = "(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Holder;";
      String holderLookup = "(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;";
      for (String owner : List.of(
         "net/minecraft/world/level/LevelAccessor",
         "net/minecraft/world/level/LevelReader",
         "net/minecraft/world/level/CommonLevelAccessor",
         "net/minecraft/world/level/WorldGenLevel",
         "net/minecraft/world/level/ServerLevelAccessor",
         "net/minecraft/world/level/Level",
         "net/minecraft/server/level/ServerLevel",
         "net/minecraft/server/level/WorldGenRegion",
         "net/minecraft/client/multiplayer/ClientLevel",
         "net/minecraft/core/RegistryAccess",
         "net/minecraft/core/RegistryAccess$Frozen",
         "net/minecraft/core/HolderLookup$Provider"
      )) {
         m.put(
            new JarPatcher.Target(owner, "holderOrThrow", holderOrThrow),
            new JarPatcher.Target(STATICS, "holderOrThrow", "(Ljava/lang/Object;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Holder;")
         );
         m.put(
            new JarPatcher.Target(owner, "holder", holderLookup),
            new JarPatcher.Target(STATICS, "holderLookupHolder", "(Ljava/lang/Object;Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;")
         );
      }

      for (String owner : List.of("net/minecraft/core/Holder", "net/minecraft/core/Holder$Reference", "net/minecraft/core/Holder$Direct")) {
         m.put(
            new JarPatcher.Target(owner, "getKey", "()Lnet/minecraft/resources/ResourceKey;"),
            new JarPatcher.Target(STATICS, "holderKey", "(Lnet/minecraft/core/Holder;)Lnet/minecraft/resources/ResourceKey;")
         );
      }

      m.put(
         new JarPatcher.Target("net/minecraft/world/item/component/ItemContainerContents", "getSlots", "()I"),
         new JarPatcher.Target(STATICS, "containerContentsSlots", null)
      );
      m.put(
         new JarPatcher.Target("net/minecraft/world/item/component/ItemContainerContents", "getStackInSlot", "(I)Lnet/minecraft/world/item/ItemStack;"),
         new JarPatcher.Target(STATICS, "containerContentsStack", null)
      );
      m.put(new JarPatcher.Target("net/minecraft/world/item/DyeColor", "getTag", "()Lnet/minecraft/tags/TagKey;"), new JarPatcher.Target(STATICS, "dyeTag", null));
      // o TooltipContext e comum: o level() dele tem de ir para uma classe comum, nao para o ModelExt do cliente
      put(m, "net/minecraft/world/item/Item$TooltipContext", "level", "()Lnet/minecraft/world/level/Level;", STATICS, "tooltipLevel", "(Ljava/lang/Object;)Lnet/minecraft/world/level/Level;");
      commonExtensions(m);
      clientExtensions(m);
      return m;
   }

   private static void put(Map<JarPatcher.Target, JarPatcher.Target> m, String owner, String name, String desc, String targetOwner, String targetName, String targetDesc) {
      m.put(new JarPatcher.Target(owner, name, desc), new JarPatcher.Target(targetOwner, targetName, targetDesc));
   }

   private static void commonExtensions(Map<JarPatcher.Target, JarPatcher.Target> m) {
      String rb = "net/neoforged/neoforge/registries/RegistryBuilder";
      String cbk = "Lnet/neoforged/neoforge/registries/callback/RegistryCallback;";
      put(m, "net/minecraft/core/Registry", "addCallback", "(" + cbk + ")V", rb, "neobridge$addCallback", "(Lnet/minecraft/core/Registry;" + cbk + ")V");
      put(m, "net/minecraft/core/Registry", "addCallback", "(Ljava/lang/Class;" + cbk + ")V", rb, "neobridge$addCallback", "(Lnet/minecraft/core/Registry;Ljava/lang/Class;" + cbk + ")V");
      put(m, "net/minecraft/server/packs/resources/SimpleJsonResourceReloadListener", "makeConditionalOps", "()Lnet/neoforged/neoforge/common/conditions/ConditionalOps;",
         STATICS, "conditionalOps", "(Ljava/lang/Object;)Lnet/neoforged/neoforge/common/conditions/ConditionalOps;");
      put(m, "net/minecraft/server/packs/resources/SimplePreparableReloadListener", "getContext", "()Lnet/neoforged/neoforge/common/conditions/ICondition$IContext;",
         STATICS, "conditionContext", "(Ljava/lang/Object;)Lnet/neoforged/neoforge/common/conditions/ICondition$IContext;");
      put(m, "net/minecraft/server/packs/resources/SimplePreparableReloadListener", "getRegistryLookup", "()Lnet/minecraft/core/HolderLookup$Provider;",
         STATICS, "reloadLookup", "(Ljava/lang/Object;)Lnet/minecraft/core/HolderLookup$Provider;");
      put(m, "net/minecraft/server/packs/repository/BuiltInPackSource", "fromName", "(Ljava/util/function/Function;)Lnet/minecraft/server/packs/repository/Pack$ResourcesSupplier;",
         STATICS, "packFromName", null);
      // o que o Mekanism usa
      put(m, "net/minecraft/core/Registry", "getKeyOrNull", "(Ljava/lang/Object;)Lnet/minecraft/resources/ResourceLocation;", STATICS, "getKeyOrNull", "(Lnet/minecraft/core/Registry;Ljava/lang/Object;)Lnet/minecraft/resources/ResourceLocation;");
      put(m, "net/minecraft/core/component/DataComponentMap$Builder", "set", "(Ljava/util/function/Supplier;Ljava/lang/Object;)Lnet/minecraft/core/component/DataComponentMap$Builder;", STATICS, "componentSet", null);
      put(m, "net/minecraft/world/level/block/entity/BlockEntity$DataComponentInput", "get", "(Ljava/util/function/Supplier;)Ljava/lang/Object;", STATICS, "componentGet", null);
      put(m, "net/minecraft/world/level/block/entity/BlockEntity$DataComponentInput", "getOrDefault", "(Ljava/util/function/Supplier;Ljava/lang/Object;)Ljava/lang/Object;", STATICS, "componentGetOrDefault", null);
      put(m, "net/minecraft/world/item/crafting/Ingredient", "getValues", "()[Lnet/minecraft/world/item/crafting/Ingredient$Value;", STATICS, "ingredientValues", null);
      put(m, "net/minecraft/world/effect/MobEffectInstance", "getCures", "()Ljava/util/Set;", STATICS, "effectCures", null);
      put(m, "net/minecraft/world/entity/EntityType", "getTags", "()Ljava/util/stream/Stream;", STATICS, "entityTypeTags", null);
      put(
         m,
         "net/minecraft/client/particle/ParticleEngine",
         "addBlockHitEffects",
         "(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;)V",
         STATICS + "$Client",
         "addBlockHitEffects",
         null
      );
      put(m, "com/mojang/math/Transformation", "isIdentity", "()Z", STATICS, "transformationIsIdentity", null);
      put(m, "com/mojang/math/Transformation", "rotateTransform", "(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/Direction;", STATICS, "rotateTransform", null);
      // NeoForge acrescenta ao ResourceLocation (o Draconic ordena assim as suas listas)
      put(m, "net/minecraft/resources/ResourceLocation", "compareNamespaced", "(Lnet/minecraft/resources/ResourceLocation;)I", STATICS, "compareNamespaced", null);
      // IFriendlyByteBufExtension.writeByte(byte) (tambem chamado na RegistryFriendlyByteBuf): pela resolucao em tempo
      // real devolvia o buffer sem escrever, e o cliente lia os dados dos cabos do AE2 desalinhados
      put(m, "net/minecraft/network/FriendlyByteBuf", "writeByte", "(B)Lnet/minecraft/network/FriendlyByteBuf;", STATICS, "writeByte", null);
      String bs = "Lnet/minecraft/world/level/block/state/BlockState;";
      put(m, "net/minecraft/world/level/block/state/BlockState", "getAppearance",
         "(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;" + bs + "Lnet/minecraft/core/BlockPos;)" + bs,
         STATICS, "appearance", null);
      // geracao de dados (nunca corre no jogo, mas as classes de datagen tem de carregar)
      put(m, "net/minecraft/data/DataGenerator", "addProvider", "(ZLnet/minecraft/data/DataProvider;)Lnet/minecraft/data/DataProvider;", STATICS, "dataAddProvider", null);
      put(m, "net/minecraft/data/DataGenerator", "getPackOutput", "()Lnet/minecraft/data/PackOutput;", STATICS, "dataPackOutput", null);
      String cond = "[Lnet/neoforged/neoforge/common/conditions/ICondition;";
      put(m, "net/minecraft/data/recipes/RecipeOutput", "accept",
         "(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/item/crafting/Recipe;Lnet/minecraft/advancements/AdvancementHolder;" + cond + ")V",
         STATICS, "recipeAccept", null);
      put(m, "net/minecraft/data/recipes/RecipeOutput", "withConditions", "(" + cond + ")Lnet/minecraft/data/recipes/RecipeOutput;", STATICS, "recipeWithConditions", null);
      String intrinsic = "net/minecraft/data/tags/IntrinsicHolderTagsProvider$IntrinsicTagAppender";
      put(m, intrinsic, "addTags", "([Lnet/minecraft/tags/TagKey;)L" + intrinsic + ";", STATICS, "intrinsicAddTags", null);
      String appender = "net/minecraft/data/tags/TagsProvider$TagAppender";
      put(m, appender, "getInternalBuilder", "()Lnet/minecraft/tags/TagBuilder;", STATICS, "tagBuilder", null);
      put(m, appender, "add", "(Lnet/minecraft/tags/TagEntry;)L" + appender + ";", STATICS, "tagAddEntry", null);
      put(m, appender, "remove", "(Lnet/minecraft/resources/ResourceLocation;[Lnet/minecraft/resources/ResourceLocation;)L" + appender + ";", STATICS, "tagRemove", null);
      put(m, "net/minecraft/world/level/storage/loot/LootTable", "addPool", "(Lnet/minecraft/world/level/storage/loot/LootPool;)V", STATICS, "addPool", null);
      put(m, "net/minecraft/data/loot/LootTableProvider", "getTables", "()Ljava/util/List;", STATICS, "lootTables", null);
      String modelData = "Lnet/neoforged/neoforge/client/model/data/ModelData;";
      for (String owner : List.of(
         "net/minecraft/world/level/BlockAndTintGetter",
         "net/minecraft/world/level/Level",
         "net/minecraft/client/multiplayer/ClientLevel",
         "net/minecraft/client/renderer/chunk/RenderChunkRegion"
      )) {
         put(m, owner, "getModelData", "(Lnet/minecraft/core/BlockPos;)" + modelData, STATICS, "blockModelData",
            "(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)" + modelData);
      }

      // No Forge o post devolve se o evento ficou cancelado; aqui devolve o evento, e sem isto a chamada do Forge nao
      // encontrava nada e virava uma chamada ignorada. So casa com mods Forge: os de NeoForge chamam (Event)Event.
      put(
         m,
         "net/neoforged/bus/api/IEventBus",
         "post",
         "(Lnet/neoforged/bus/api/Event;)Z",
         STATICS,
         "postForgeEvent",
         "(Lnet/neoforged/bus/api/IEventBus;Lnet/neoforged/bus/api/Event;)Z"
      );

      for (String owner : List.of("net/minecraft/server/network/ServerGamePacketListenerImpl", "net/minecraft/server/network/ServerCommonPacketListenerImpl")) {
         put(m, owner, "getConnection", "()Lnet/minecraft/network/Connection;", STATICS, "connection",
            "(Lnet/minecraft/server/network/ServerCommonPacketListenerImpl;)Lnet/minecraft/network/Connection;");
      }
      String dm = "dev/neobridge/registry/DataMapLoader";
      String ci = "dev/neobridge/compat/CustomIngredientBridge";
      put(
         m,
         "net/minecraft/commands/synchronization/ArgumentTypeInfos",
         "registerByClass",
         "(Ljava/lang/Class;Lnet/minecraft/commands/synchronization/ArgumentTypeInfo;)Lnet/minecraft/commands/synchronization/ArgumentTypeInfo;",
         STATICS,
         "registerArgumentByClass",
         null
      );
      for (String owner : List.of("net/minecraft/core/Holder", "net/minecraft/core/Holder$Reference", "net/minecraft/core/Holder$Direct")) {
         put(
            m,
            owner,
            "getData",
            "(Lnet/neoforged/neoforge/registries/datamaps/DataMapType;)Ljava/lang/Object;",
            dm,
            "holderData",
            "(Lnet/minecraft/core/Holder;Lnet/neoforged/neoforge/registries/datamaps/DataMapType;)Ljava/lang/Object;"
         );
         put(m, owner, "getDelegate", "()Lnet/minecraft/core/Holder;", STATICS, "holderDelegate", "(Lnet/minecraft/core/Holder;)Lnet/minecraft/core/Holder;");
      }

      for (String owner : List.of(
         "net/minecraft/core/Registry",
         "net/minecraft/core/WritableRegistry",
         "net/minecraft/core/MappedRegistry",
         "net/minecraft/core/DefaultedRegistry",
         "net/minecraft/core/DefaultedMappedRegistry"
      )) {
         put(
            m,
            owner,
            "getData",
            "(Lnet/neoforged/neoforge/registries/datamaps/DataMapType;Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;",
            dm,
            "registryData",
            "(Ljava/lang/Object;Lnet/neoforged/neoforge/registries/datamaps/DataMapType;Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"
         );
         put(
            m,
            owner,
            "getDataMap",
            "(Lnet/neoforged/neoforge/registries/datamaps/DataMapType;)Ljava/util/Map;",
            dm,
            "registryDataMap",
            "(Ljava/lang/Object;Lnet/neoforged/neoforge/registries/datamaps/DataMapType;)Ljava/util/Map;"
         );
         // o resto do IRegistryExtension (ex.: o Create usa ITEM.containsValue para os itens com render proprio)
         String rk = "Lnet/minecraft/resources/ResourceKey;";
         String rl = "Lnet/minecraft/resources/ResourceLocation;";
         put(m, owner, "containsValue", "(Ljava/lang/Object;)Z", STATICS, "registryContainsValue", "(Ljava/lang/Object;Ljava/lang/Object;)Z");
         put(m, owner, "getId", "(" + rk + ")I", STATICS, "registryIdOf", "(Ljava/lang/Object;" + rk + ")I");
         put(m, owner, "getId", "(" + rl + ")I", STATICS, "registryIdOf", "(Ljava/lang/Object;" + rl + ")I");
         put(m, owner, "resolve", "(" + rl + ")" + rl, STATICS, "registryResolve", "(Ljava/lang/Object;" + rl + ")" + rl);
         put(m, owner, "resolve", "(" + rk + ")" + rk, STATICS, "registryResolve", "(Ljava/lang/Object;" + rk + ")" + rk);
         put(m, owner, "getMaxId", "()I", STATICS, "registryMaxId", "(Ljava/lang/Object;)I");
         put(m, owner, "doesSync", "()Z", STATICS, "registryDoesSync", "(Ljava/lang/Object;)Z");
         put(m, owner, "addAlias", "(" + rl + rl + ")V", STATICS, "registryAddAlias", "(Ljava/lang/Object;" + rl + rl + ")V");
      }

      put(m, "net/minecraft/core/NonNullList", "copyOf", "(Ljava/util/Collection;)Lnet/minecraft/core/NonNullList;", STATICS, "nonNullListCopyOf", null);
      put(
         m,
         "net/minecraft/core/particles/BlockParticleOption",
         "setPos",
         "(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/particles/BlockParticleOption;",
         STATICS,
         "particleSetPos",
         null
      );
      put(
         m,
         "net/minecraft/world/item/crafting/Ingredient",
         "getCustomIngredient",
         "()Lnet/neoforged/neoforge/common/crafting/ICustomIngredient;",
         ci,
         "getCustomIngredient",
         null
      );
      put(m, "net/minecraft/world/item/crafting/Ingredient", "isSimple", "()Z", ci, "isSimple", null);
      put(m, "net/minecraft/world/item/crafting/Ingredient", "isCustom", "()Z", ci, "isCustom", null);
      put(m, "net/minecraft/world/item/crafting/Ingredient", "hasNoItems", "()Z", ci, "hasNoItems", null);
      put(m, "net/minecraft/world/item/crafting/ShapedRecipePattern", "setCraftingSize", "(II)V", STATICS, "setCraftingSize", null);
      put(
         m,
         "net/minecraft/world/item/alchemy/PotionBrewing$Builder",
         "addRecipe",
         "(Lnet/neoforged/neoforge/common/brewing/IBrewingRecipe;)V",
         STATICS,
         "addBrewingRecipe",
         null
      );
      put(m, "net/minecraft/world/item/alchemy/PotionBrewing", "getRecipes", "()Ljava/util/List;", STATICS, "brewingRecipes", null);
      put(
         m,
         "net/minecraft/world/item/AxeItem",
         "getAxeStrippingState",
         "(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;",
         STATICS,
         "axeStrip",
         null
      );
      String emptyDesc = "(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/item/ItemStack;)Z";
      for (String owner : List.of(
         "net/minecraft/world/item/DispensibleContainerItem",
         "net/minecraft/world/item/BucketItem",
         "net/minecraft/world/item/SolidBucketItem",
         "net/minecraft/world/item/MobBucketItem"
      )) {
         put(m, owner, "emptyContents", emptyDesc, STATICS, "emptyContents", "(Lnet/minecraft/world/item/DispensibleContainerItem;" + emptyDesc.substring(1));
      }

      put(m, "net/minecraft/world/item/DyeColor", "getColor", "(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/DyeColor;", STATICS, "dyeColorOf", null);
      put(m, "net/minecraft/world/item/Rarity", "getStyleModifier", "()Ljava/util/function/UnaryOperator;", STATICS, "rarityStyle", null);
      String soundDesc = "(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;";
      for (String owner : List.of(
         "net/minecraft/world/level/block/BucketPickup",
         "net/minecraft/world/level/block/LiquidBlock",
         "net/minecraft/world/level/block/SimpleWaterloggedBlock",
         "net/minecraft/world/level/block/PowderSnowBlock"
      )) {
         put(m, owner, "getPickupSound", soundDesc, STATICS, "pickupSound", "(Lnet/minecraft/world/level/block/BucketPickup;" + soundDesc.substring(1));
      }

      for (String owner : List.of("net/minecraft/world/level/BlockGetter", "net/minecraft/world/level/LevelReader", "net/minecraft/world/level/BlockAndTintGetter")) {
         put(
            m,
            owner,
            "getAuxLightManager",
            "(Lnet/minecraft/core/BlockPos;)Lnet/neoforged/neoforge/common/world/AuxiliaryLightManager;",
            STATICS,
            "auxLight",
            "(Ljava/lang/Object;Lnet/minecraft/core/BlockPos;)Lnet/neoforged/neoforge/common/world/AuxiliaryLightManager;"
         );
      }

      for (String owner : List.of(
         "net/minecraft/world/level/LevelReader",
         "net/minecraft/world/level/LevelAccessor",
         "net/minecraft/world/level/CommonLevelAccessor",
         "net/minecraft/world/level/WorldGenLevel",
         "net/minecraft/world/level/ServerLevelAccessor"
      )) {
         put(m, owner, "isAreaLoaded", "(Lnet/minecraft/core/BlockPos;I)Z", STATICS, "isAreaLoaded", "(Ljava/lang/Object;Lnet/minecraft/core/BlockPos;I)Z");
      }

      for (String owner : List.of(
         "net/minecraft/world/level/BlockAndTintGetter",
         "net/minecraft/world/level/LevelReader",
         "net/minecraft/world/level/LevelAccessor",
         "net/minecraft/world/level/Level",
         "net/minecraft/client/multiplayer/ClientLevel"
      )) {
         put(m, owner, "getShade", "(FFFZ)F", STATICS, "shade", "(Ljava/lang/Object;FFFZ)F");
      }

      String taskType = "Lnet/minecraft/server/network/ConfigurationTask$Type;)V";
      for (String owner : List.of(
         "net/minecraft/network/protocol/configuration/ServerConfigurationPacketListener",
         "net/minecraft/server/network/ServerConfigurationPacketListenerImpl"
      )) {
         put(m, owner, "finishCurrentTask", "(" + taskType, STATICS, "finishCurrentTask", "(Ljava/lang/Object;" + taskType);
      }

      put(m, "net/minecraft/server/MinecraftServer", "getTickTime", "(Lnet/minecraft/resources/ResourceKey;)[J", STATICS, "tickTime", null);
      put(m, "net/minecraft/world/level/block/ComposterBlock", "getValue", "(Lnet/minecraft/world/item/ItemStack;)F", STATICS, "compostValue", null);
      String arrowDesc = "(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)Z";
      for (String owner : List.of("net/minecraft/world/item/ArrowItem", "net/minecraft/world/item/SpectralArrowItem", "net/minecraft/world/item/TippedArrowItem")) {
         put(m, owner, "isInfinite", arrowDesc, STATICS, "arrowInfinite", "(Ljava/lang/Object;" + arrowDesc.substring(1));
      }

      put(
         m,
         "net/minecraft/world/item/BlockItem",
         "removeFromBlockToItemMap",
         "(Ljava/util/Map;Lnet/minecraft/world/item/Item;)V",
         STATICS,
         "removeFromBlockToItemMap",
         "(Ljava/lang/Object;Ljava/util/Map;Lnet/minecraft/world/item/Item;)V"
      );
      put(
         m,
         "net/minecraft/world/item/crafting/RecipeType",
         "simple",
         "(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/world/item/crafting/RecipeType;",
         STATICS,
         "simpleRecipeType",
         null
      );
   }

   /** Descritor com o recetor como Object: o verificador nao precisa de carregar o tipo (classes so-cliente). */
   private static String obj(String desc) {
      return "(Ljava/lang/Object;" + desc.substring(1);
   }

   private static void clientExtensions(Map<JarPatcher.Target, JarPatcher.Target> m) {
      String me = "dev/neobridge/compat/client/ModelExt";
      put(m, "net/minecraft/client/resources/model/ModelManager", "getModelBakery", "()Lnet/minecraft/client/resources/model/ModelBakery;", me, "getModelBakery", null);
      put(m, "net/minecraft/client/resources/model/ModelBaker", "getTopLevelModel", "(Lnet/minecraft/client/resources/model/ModelResourceLocation;)Lnet/minecraft/client/resources/model/UnbakedModel;", me, "getTopLevelModel", null);
      put(m, "net/minecraft/client/renderer/ItemBlockRenderTypes", "setRenderLayer", "(Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/client/renderer/RenderType;)V", me, "setRenderLayer", "(Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/client/renderer/RenderType;)V");
      String bm = "net/minecraft/client/resources/model/BakedModel";
      String md = "Lnet/neoforged/neoforge/client/model/data/ModelData;";
      String rt = "Lnet/minecraft/client/renderer/RenderType;";
      String state = "Lnet/minecraft/world/level/block/state/BlockState;";
      put(m, bm, "getQuads", "(" + state + "Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;" + md + rt + ")Ljava/util/List;", me, "getQuads", obj("(" + state + "Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;" + md + rt + ")Ljava/util/List;"));
      put(m, bm, "getModelData", "(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;" + state + md + ")" + md, me, "getModelData", obj("(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;" + state + md + ")" + md));
      put(m, bm, "getRenderTypes", "(" + state + "Lnet/minecraft/util/RandomSource;" + md + ")Lnet/neoforged/neoforge/client/ChunkRenderTypeSet;", me, "getRenderTypes", obj("(" + state + "Lnet/minecraft/util/RandomSource;" + md + ")Lnet/neoforged/neoforge/client/ChunkRenderTypeSet;"));
      put(m, bm, "getRenderTypes", "(Lnet/minecraft/world/item/ItemStack;Z)Ljava/util/List;", me, "getRenderTypes", obj("(Lnet/minecraft/world/item/ItemStack;Z)Ljava/util/List;"));
      put(m, bm, "getRenderPasses", "(Lnet/minecraft/world/item/ItemStack;Z)Ljava/util/List;", me, "getRenderPasses", obj("(Lnet/minecraft/world/item/ItemStack;Z)Ljava/util/List;"));
      put(
         m,
         bm,
         "applyTransform",
         "(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Z)Lnet/minecraft/client/resources/model/BakedModel;",
         me,
         "applyTransform",
         obj("(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Z)Lnet/minecraft/client/resources/model/BakedModel;")
      );
      put(m, bm, "getParticleIcon", "(" + md + ")Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;", me, "getParticleIcon", obj("(" + md + ")Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"));
      put(m, bm, "useAmbientOcclusion", "(" + state + md + rt + ")Lnet/neoforged/neoforge/common/util/TriState;", me, "useAmbientOcclusion", obj("(" + state + md + rt + ")Lnet/neoforged/neoforge/common/util/TriState;"));
      // getModelData nao se poe aqui: ja esta no commonExtensions a apontar ao VanillaStatics, que faz o mesmo (e com
      // instanceof em vez de cast). Punha-lo outra vez mandava-o para o ModelExt, e como esta tabela e a mesma nos dois
      // lados um level.getModelData(pos) do lado do servidor (getAppearance do AE2 e do Create) ia carregar o ModelExt,
      // que e so-cliente: NoClassDefFoundError num servidor dedicado.

      put(
         m,
         "net/minecraft/client/renderer/block/ModelBlockRenderer",
         "tesselateBlock",
         "(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/client/resources/model/BakedModel;"
            + state
            + "Lnet/minecraft/core/BlockPos;Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZLnet/minecraft/util/RandomSource;JI"
            + md
            + rt
            + ")V",
         me,
         "tesselateBlock",
         null
      );
      put(
         m,
         "net/minecraft/client/renderer/block/ModelBlockRenderer",
         "renderModel",
         "(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            + state
            + "Lnet/minecraft/client/resources/model/BakedModel;FFFII"
            + md
            + rt
            + ")V",
         me,
         "renderModel",
         null
      );
      put(
         m,
         "net/minecraft/client/renderer/block/BlockRenderDispatcher",
         "renderSingleBlock",
         "(" + state + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II" + md + rt + ")V",
         me,
         "renderSingleBlock",
         null
      );
      String bulk = "(Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lnet/minecraft/client/renderer/block/model/BakedQuad;FFFFIIZ)V";
      for (String owner : List.of("com/mojang/blaze3d/vertex/VertexConsumer", "com/mojang/blaze3d/vertex/BufferBuilder")) {
         put(m, owner, "putBulkData", bulk, me, "putBulkData", obj(bulk));
      }

      put(m, "net/minecraft/client/renderer/block/model/BakedQuad", "hasAmbientOcclusion", "()Z", me, "hasAmbientOcclusion", null);
      put(
         m,
         "net/minecraft/client/resources/model/ModelBaker",
         "bake",
         "(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/resources/model/ModelState;Ljava/util/function/Function;)Lnet/minecraft/client/resources/model/BakedModel;",
         me,
         "bake",
         obj("(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/resources/model/ModelState;Ljava/util/function/Function;)Lnet/minecraft/client/resources/model/BakedModel;")
      );
      put(
         m,
         "net/minecraft/client/resources/model/ModelResourceLocation",
         "standalone",
         "(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/resources/model/ModelResourceLocation;",
         me,
         "standalone",
         null
      );
      put(m, "net/minecraft/client/gui/GuiGraphics", "drawString", "(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;FFIZ)I", me, "drawString", null);
      put(m, "net/minecraft/client/gui/GuiGraphics", "drawString", "(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I", me, "drawString", null);
      put(
         m,
         "net/minecraft/client/gui/GuiGraphics",
         "renderTooltip",
         "(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;II)V",
         me,
         "renderTooltip",
         null
      );
      put(
         m,
         "net/minecraft/client/gui/screens/inventory/tooltip/TooltipRenderUtil",
         "renderTooltipBackground",
         "(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIII)V",
         me,
         "renderTooltipBackground",
         null
      );
      put(m, "net/minecraft/client/gui/Font", "ellipsize", "(Lnet/minecraft/network/chat/FormattedText;I)Lnet/minecraft/network/chat/FormattedText;", me, "ellipsize", null);
      put(m, "net/minecraft/client/Minecraft", "getLocale", "()Ljava/util/Locale;", me, "javaLocale", "(Ljava/lang/Object;)Ljava/util/Locale;");
      put(m, "net/minecraft/client/resources/language/LanguageManager", "getJavaLocale", "()Ljava/util/Locale;", me, "javaLocale", "(Ljava/lang/Object;)Ljava/util/Locale;");
      put(m, "net/minecraft/client/Minecraft", "getItemColors", "()Lnet/minecraft/client/color/item/ItemColors;", me, "itemColors", null);
      put(
         m,
         "net/minecraft/client/renderer/ItemBlockRenderTypes",
         "setRenderLayer",
         "(Lnet/minecraft/world/level/block/Block;" + rt + ")V",
         me,
         "setRenderLayer",
         null
      );
      put(
         m,
         "net/minecraft/client/renderer/ItemBlockRenderTypes",
         "setRenderLayer",
         "(Lnet/minecraft/world/level/block/Block;Ljava/util/function/Predicate;)V",
         me,
         "setRenderLayer",
         null
      );
      for (String owner : List.of("com/mojang/blaze3d/pipeline/RenderTarget", "com/mojang/blaze3d/pipeline/TextureTarget", "com/mojang/blaze3d/pipeline/MainTarget")) {
         put(m, owner, "enableStencil", "()V", me, "enableStencil", "(Ljava/lang/Object;)V");
      }

      put(m, "net/minecraft/client/KeyMapping", "isConflictContextAndModifierActive", "()Z", me, "isConflictContextAndModifierActive", "(Ljava/lang/Object;)Z");
      put(
         m,
         "net/minecraft/client/particle/TerrainParticle",
         "updateSprite",
         "(" + state + "Lnet/minecraft/core/BlockPos;)Lnet/minecraft/client/particle/TerrainParticle;",
         me,
         "updateSprite",
         null
      );
      put(
         m,
         "net/minecraft/client/renderer/blockentity/BlockEntityRenderer",
         "getRenderBoundingBox",
         "(Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/world/phys/AABB;",
         me,
         "renderBoundingBox",
         "(Ljava/lang/Object;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lnet/minecraft/world/phys/AABB;"
      );
   }

   /**
    * Campos que o NeoForge adiciona a classes vanilla. GETFIELD/PUTFIELD (ou estaticos) viram chamadas a
    * getters/setters estaticos.
    */
   static final Map<JarPatcher.Target, String[]> FIELD_REDIRECTS = fieldRedirects();

   /**
    * owner+desc do construtor NeoForge -&gt; {helperOwner, helper, helperDesc, desc vanilla}. O helper consome os ultimos
    * argumentos da pilha e deixa os que o construtor vanilla espera.
    */
   static final Map<String, String[]> CTOR_ARG_ADAPTERS = Map.of(
      // o NeoForge deixa criar o tipo de uma tarefa de configuracao a partir de um ResourceLocation; o vanilla so com texto
      "net/minecraft/server/network/ConfigurationTask$Type(Lnet/minecraft/resources/ResourceLocation;)V",
      new String[]{
         STATICS,
         "configurationTaskId",
         "(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/String;",
         "(Ljava/lang/String;)V"
      },
      "net/minecraft/world/item/SwordItem(Lnet/minecraft/world/item/Tier;Lnet/minecraft/world/item/Item$Properties;Lnet/minecraft/world/item/component/Tool;)V",
      new String[]{
         STATICS,
         "toolProperties",
         "(Lnet/minecraft/world/item/Item$Properties;Lnet/minecraft/world/item/component/Tool;)Lnet/minecraft/world/item/Item$Properties;",
         "(Lnet/minecraft/world/item/Tier;Lnet/minecraft/world/item/Item$Properties;)V"
      }
   );

   /** Construtores NeoForge traduzidos por passagens proprias (adaptCreativeTabConstructor), owner+desc. */
   static final Set<String> SPECIAL_CTOR_ADAPTERS = Set.of(
      "net/minecraft/world/item/CreativeModeTab(Lnet/minecraft/world/item/CreativeModeTab$Builder;)V"
   );

   private static Map<JarPatcher.Target, String[]> fieldRedirects() {
      Map<JarPatcher.Target, String[]> m = new HashMap<>();
      for (String owner : List.of("net/minecraft/world/level/Level", "net/minecraft/server/level/ServerLevel", "net/minecraft/client/multiplayer/ClientLevel")) {
         m.put(new JarPatcher.Target(owner, "captureBlockSnapshots", "Z"), new String[]{STATICS, "levelBooleanField", "setLevelBooleanField"});
         m.put(new JarPatcher.Target(owner, "restoringBlockSnapshots", "Z"), new String[]{STATICS, "levelBooleanField", "setLevelBooleanField"});
         m.put(new JarPatcher.Target(owner, "capturedBlockSnapshots", "Ljava/util/ArrayList;"), new String[]{STATICS, "levelSnapshots", "setLevelSnapshots"});
      }

      m.put(new JarPatcher.Target("net/minecraft/world/entity/item/ItemEntity", "lifespan", "I"), new String[]{STATICS, "itemLifespan", "setItemLifespan"});
      m.put(new JarPatcher.Target("net/minecraft/client/renderer/block/model/BlockModel", "customData", "Lnet/neoforged/neoforge/client/model/geometry/BlockGeometryBakingContext;"), new String[]{"dev/neobridge/compat/client/ModelExt", "customData", null});
      m.put(new JarPatcher.Target("net/minecraft/world/item/crafting/Recipe", "CONDITIONAL_CODEC", "Lcom/mojang/serialization/Codec;"), new String[]{STATICS, "recipeConditionalCodec", null});
      m.put(new JarPatcher.Target("net/minecraft/advancements/Advancement", "CONDITIONAL_CODEC", "Lcom/mojang/serialization/Codec;"), new String[]{STATICS, "advancementConditionalCodec", null});
      m.put(new JarPatcher.Target("net/minecraft/world/phys/AABB", "INFINITE", "Lnet/minecraft/world/phys/AABB;"), new String[]{STATICS, "aabbInfinite", null});
      return Map.copyOf(m);
   }
   private static final String EVENT_BUS = "net/neoforged/bus/api/IEventBus";
   private static final String TYPED_LISTENERS = "dev/neobridge/event/TypedListeners";
   private static final String CONSUMER = "Ljava/util/function/Consumer;";
   private static final Set<String> UNTYPED_ADD_LISTENER = Set.of(
      "(Ljava/util/function/Consumer;)V",
      "(Lnet/neoforged/bus/api/EventPriority;Ljava/util/function/Consumer;)V",
      "(Lnet/neoforged/bus/api/EventPriority;ZLjava/util/function/Consumer;)V",
      "(ZLjava/util/function/Consumer;)V"
   );

   @SafeVarargs
   private static Map<JarPatcher.Target, JarPatcher.Target> merge(Map<JarPatcher.Target, JarPatcher.Target>... maps) {
      Map<JarPatcher.Target, JarPatcher.Target> out = new HashMap<>();
      for (Map<JarPatcher.Target, JarPatcher.Target> map : maps) {
         out.putAll(map);
      }

      return Map.copyOf(out);
   }

   private JarPatcher() {
   }

   public static void patch(Path input, Path output) throws IOException {
      patch(input, output, Set.of());
   }

   // ---- hierarquia: os redirecionamentos tambem valem quando o mod chama a API por uma subclasse ----

   /** nome+descritor de todos os membros redirecionados: so estes justificam subir na hierarquia. */
   private static final Set<String> REDIRECTED_MEMBERS = redirectedMembers();
   private static final ThreadLocal<Map<String, String[]>> JAR_PARENTS = ThreadLocal.withInitial(HashMap::new);
   /** membros declarados pelas classes do jar: um override do mod nao deve ser trocado pelo helper. */
   private static final ThreadLocal<Map<String, Set<String>>> JAR_MEMBERS = ThreadLocal.withInitial(HashMap::new);
   private static final Map<String, String[]> GAME_PARENTS = new java.util.concurrent.ConcurrentHashMap<>();
   private static final String[] NO_PARENTS = new String[0];
   private static volatile List<java.util.zip.ZipFile> gameJars = List.of();

   private static Set<String> redirectedMembers() {
      Set<String> out = new java.util.HashSet<>();
      REDIRECTS.keySet().forEach(t -> out.add(t.name() + t.desc()));
      FIELD_REDIRECTS.keySet().forEach(t -> out.add(t.name() + t.desc()));
      return Set.copyOf(out);
   }

   /** Producao: as classes do Minecraft em nomes Mojang vem destes jars (o classloader so tem intermediary). */
   public static synchronized void useGameJars(List<Path> jars) throws IOException {
      closeGameJars();
      List<java.util.zip.ZipFile> opened = new ArrayList<>();
      for (Path p : jars) {
         opened.add(new java.util.zip.ZipFile(p.toFile()));
      }

      gameJars = List.copyOf(opened);
      GAME_PARENTS.clear();
   }

   public static synchronized void closeGameJars() {
      for (java.util.zip.ZipFile z : gameJars) {
         try {
            z.close();
         } catch (IOException ignored) {
         }
      }

      gameJars = List.of();
      GAME_PARENTS.clear();
   }

   private static String[] parentsOf(byte[] bytes) {
      ClassReader r = new ClassReader(bytes);
      List<String> parents = new ArrayList<>();
      if (r.getSuperName() != null) {
         parents.add(r.getSuperName());
      }

      parents.addAll(List.of(r.getInterfaces()));
      return parents.toArray(String[]::new);
   }

   private static String[] parents(String name) {
      String[] fromJar = JAR_PARENTS.get().get(name);
      if (fromJar != null) {
         return fromJar;
      }

      // as classes que o proprio NeoBridge fornece (BakedModelWrapper...) nao estao nos jars do jogo
      String[] ours = name.startsWith("net/neoforged/") ? ApiIndex.parents(name) : null;
      if (ours != null) {
         return ours;
      }

      return GAME_PARENTS.computeIfAbsent(name, n -> {
         try {
            for (java.util.zip.ZipFile z : gameJars) {
               java.util.zip.ZipEntry e = z.getEntry(n + ".class");
               if (e != null) {
                  try (InputStream in = z.getInputStream(e)) {
                     return parentsOf(in.readAllBytes());
                  }
               }
            }

            if (gameJars.isEmpty()) {
               try (InputStream in = JarPatcher.class.getClassLoader().getResourceAsStream(n + ".class")) {
                  if (in != null) {
                     return parentsOf(in.readAllBytes());
                  }
               }
            }
         } catch (IOException | RuntimeException ignored) {
         }

         return NO_PARENTS;
      });
   }

   /** Bytes de uma classe do jogo em nomes Mojang (jars do jogo em producao; classloader em desenvolvimento), ou null. */
   static byte[] gameClassBytes(String name) {
      try {
         for (java.util.zip.ZipFile z : gameJars) {
            java.util.zip.ZipEntry e = z.getEntry(name + ".class");
            if (e != null) {
               try (InputStream in = z.getInputStream(e)) {
                  return in.readAllBytes();
               }
            }
         }

         if (gameJars.isEmpty()) {
            try (InputStream in = JarPatcher.class.getClassLoader().getResourceAsStream(name + ".class")) {
               return in == null ? null : in.readAllBytes();
            }
         }
      } catch (IOException | RuntimeException ignored) {
      }

      return null;
   }

   /** Procura o membro no proprio dono e depois nos ancestrais; devolve a chave encontrada (com o dono certo). */
   static <V> Target findInHierarchy(Map<Target, V> map, String owner, String name, String desc) {
      Target direct = new Target(owner, name, desc);
      if (map.containsKey(direct)) {
         return direct;
      }

      if (owner.startsWith("[") || owner.startsWith("java/") || !REDIRECTED_MEMBERS.contains(name + desc)) {
         return null;
      }

      Map<String, Set<String>> declared = JAR_MEMBERS.get();
      if (declares(declared, owner, name + desc)) {
         return null;
      }

      java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>(List.of(parents(owner)));
      Set<String> seen = new java.util.HashSet<>();
      while (!queue.isEmpty() && seen.size() < 64) {
         String c = queue.poll();
         if (!seen.add(c) || c.startsWith("java/")) {
            continue;
         }

         if (declares(declared, c, name + desc)) {
            return null;
         }

         Target t = new Target(c, name, desc);
         if (map.containsKey(t)) {
            return t;
         }

         queue.addAll(List.of(parents(c)));
      }

      return null;
   }

   /** A classe (do mod, ou fornecida pelo NeoBridge) tem mesmo o membro? Entao nao ha nada a redirecionar. */
   private static boolean declares(Map<String, Set<String>> declared, String owner, String member) {
      Set<String> members = declared.get(owner);
      if (members == null && ApiIndex.enabled && owner.startsWith("net/neoforged/")) {
         members = ApiIndex.members(owner);
      }

      return members != null && members.contains(member);
   }

   public static void patch(Path input, Path output, Set<String> mixinConfigs) throws IOException {
      try (
         JarFile jar = new JarFile(input.toFile());
         OutputStream fileOut = Files.newOutputStream(output);
         JarOutputStream out = new JarOutputStream(fileOut);
      ) {
         Map<String, String[]> jarParents = JAR_PARENTS.get();
         Map<String, Set<String>> jarMembers = JAR_MEMBERS.get();
         Map<String, ApiIndex.Info> jarIndex = new HashMap<>();
         jarParents.clear();
         jarMembers.clear();
         for (Enumeration<JarEntry> all = jar.entries(); all.hasMoreElements(); ) {
            JarEntry e = all.nextElement();
            if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF/")) {
               try (InputStream in = jar.getInputStream(e)) {
                  byte[] b = in.readAllBytes();
                  ClassNode shape = new ClassNode();
                  new ClassReader(b).accept(shape, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                  jarParents.put(shape.name, parentsOf(b));
                  Set<String> members = new java.util.HashSet<>();
                  shape.methods.forEach(m -> members.add(m.name + m.desc));
                  shape.fields.forEach(f -> members.add(f.name + f.desc));
                  jarMembers.put(shape.name, members);
                  jarIndex.put(shape.name, ApiIndex.read(shape));
               } catch (RuntimeException ignored) {
               }
            }
         }

         ApiIndex.beginJar(jarIndex);
         LATE_LINKS.get()[0] = 0;
         ADAPTED.get()[0] = 0;
         LATE_LINKED.get().clear();
         MixinTargets.RENAMED.get()[0] = 0;
         MixinTargets.GUARDED.get()[0] = 0;
         MixinTargets.RELAXED.get().clear();

         Enumeration<JarEntry> entries = jar.entries();

         while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String name = entry.getName();
            if (!isSignatureFile(name)) {
               byte[] bytes;
               try (InputStream in = jar.getInputStream(entry)) {
                  bytes = in.readAllBytes();
               }

               if (name.endsWith(".class")) {
                  bytes = patchClass(bytes);
               } else if (mixinConfigs.contains(name)) {
                  bytes = stripRefmap(bytes);
               }

               out.putNextEntry(new JarEntry(name));
               out.write(bytes);
               out.closeEntry();
            }
         }
      }

      int late = LATE_LINKS.get()[0];
      int adapted = ADAPTED.get()[0];
      int lambdas = MixinTargets.RENAMED.get()[0];
      if (lambdas > 0) {
         NeoBridge.LOG.info("  [{}] {} alvo(s) de mixin em lambdas do NeoForge traduzidos para os do Minecraft", input.getFileName(), lambdas);
      }

      int guarded = MixinTargets.GUARDED.get()[0];
      if (guarded > 0) {
         NeoBridge.LOG.debug("  [{}] {} handler(s) de mixin ficam inertes se o mod nao arrancar", input.getFileName(), guarded);
      }

      for (String relaxed : MixinTargets.RELAXED.get()) {
         NeoBridge.LOG.warn("  [{}] mixin {}; a injecao deixa de ser obrigatoria (se faltar, salta em vez de parar o jogo)", input.getFileName(), relaxed);
      }

      MixinTargets.RELAXED.get().clear();
      if (adapted > 0) {
         NeoBridge.LOG.info("  [{}] {} construtor(es)/super-chamada(s) NeoForge com argumentos a mais adaptados a versao vanilla", input.getFileName(), adapted);
      }

      if (late > 0) {
         NeoBridge.LOG.info("  [{}] {} referencia(s) a APIs em falta passam a ser resolvidas em tempo real", input.getFileName(), late);
      }

      if (DEBUG_LATE_LINK) {
         LATE_LINKED.get().forEach(m -> NeoBridge.LOG.info("    tempo real: {}", m));
      }

      LATE_LINKED.get().clear();
   }

   // ---- resolucao em tempo real (dev.neobridge.runtime.LateLink) ----

   private static final ThreadLocal<int[]> LATE_LINKS = ThreadLocal.withInitial(() -> new int[1]);
   private static final boolean DEBUG_LATE_LINK = Boolean.getBoolean("neobridge.debugLateLink");
   private static final ThreadLocal<Set<String>> LATE_LINKED = ThreadLocal.withInitial(TreeSet::new);
   static final Handle LATE_LINK_BSM = new Handle(
      Opcodes.H_INVOKESTATIC,
      "dev/neobridge/runtime/LateLink",
      "bootstrap",
      "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;ILjava/lang/Class;)Ljava/lang/invoke/CallSite;",
      false
   );

   private static final ThreadLocal<int[]> ADAPTED = ThreadLocal.withInitial(() -> new int[1]);

   /** Descritor vanilla mais curto para um invokespecial que falta (construtor ou super.metodo()), ou null. */
   static String specialPrefix(String owner, String name, String desc) {
      if (!ApiIndex.enabled) {
         return null;
      }

      boolean ctor = "<init>".equals(name);
      boolean missing = ctor ? ApiIndex.constructorMissing(owner, desc) : ApiIndex.lookup(owner, name + desc) == ApiIndex.Status.MISSING_API;
      String prefix = missing ? ApiIndex.prefixCandidate(owner, name, desc, !ctor) : null;
      if (prefix != null) {
         ADAPTED.get()[0]++;
         if (DEBUG_LATE_LINK) {
            LATE_LINKED.get().add("(adaptado) " + owner + "." + name + desc + " -> " + prefix);
         }
      }

      return prefix;
   }

   /** invokedynamic que liga o membro na primeira execucao; null se a referencia deve ficar como esta. */
   static Object[] lateLinkMethod(int opcode, String owner, String name, String desc) {
      if (!ApiIndex.enabled || name.startsWith("<")
         || ApiIndex.lookup(owner, name + desc) != ApiIndex.Status.MISSING_API) {
         return null;
      }

      LATE_LINKS.get()[0]++;
      if (DEBUG_LATE_LINK) {
         LATE_LINKED.get().add((opcode == Opcodes.INVOKESPECIAL ? "(super) " : "") + owner + "." + name + desc);
      }

      int kind = switch (opcode) {
         case Opcodes.INVOKESTATIC -> 0;
         case Opcodes.INVOKEINTERFACE -> 2;
         case Opcodes.INVOKESPECIAL -> 7;
         default -> 1;
      };
      String indyDesc = kind == 0 ? desc : "(L" + owner + ";" + desc.substring(1);
      return new Object[]{indyDesc, kind};
   }

   static Object[] lateLinkField(int opcode, String owner, String name, String desc) {
      if (!ApiIndex.enabled || ApiIndex.lookup(owner, name + ":" + desc) != ApiIndex.Status.MISSING_API) {
         return null;
      }

      LATE_LINKS.get()[0]++;
      if (DEBUG_LATE_LINK) {
         LATE_LINKED.get().add(owner + "." + name + ":" + desc);
      }

      return switch (opcode) {
         case Opcodes.GETFIELD -> new Object[]{"(L" + owner + ";)" + desc, 3};
         case Opcodes.PUTFIELD -> new Object[]{"(L" + owner + ";" + desc + ")V", 4};
         case Opcodes.GETSTATIC -> new Object[]{"()" + desc, 5};
         default -> new Object[]{"(" + desc + ")V", 6};
      };
   }

   /** Servidor dedicado: remove membros @OnlyIn(Dist.CLIENT), como o FML faz. */
   public static volatile boolean stripClientOnly;

   static byte[] patchClass(byte[] bytes) {
      if (stripClientOnly) {
         bytes = DistCleaner.stripClient(bytes);
      }

      if (ApiIndex.enabled && MixinTargets.isMixin(bytes)) {
         bytes = MixinTargets.fix(bytes);
      }

      if (mayUseConstructorRedirects(bytes)) {
         bytes = redirectConstructors(bytes);
      }

      if (new String(bytes, StandardCharsets.ISO_8859_1).contains(TAB_BUILDER_CTOR)) {
         bytes = adaptCreativeTabConstructor(bytes);
      }

      ClassReader reader = new ClassReader(bytes);
      ClassWriter writer = new ClassWriter(reader, 1);
      final boolean[] changed = new boolean[]{false};
      final JarPatcher.ClassContext context = new JarPatcher.ClassContext();
      reader.accept(new ClassVisitor(589824, writer) {
         @Override
         public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
            context.name = name;
            context.isInterface = (access & Opcodes.ACC_INTERFACE) != 0;
            // metodos privados estaticos em interfaces so existem a partir do Java 9
            context.canBridge = version >= (context.isInterface ? Opcodes.V9 : Opcodes.V1_7);
            super.visit(version, access, name, signature, superName, interfaces);
         }

         public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
         // o NeoForge tem estes metodos na classe Block, aqui estao numa interface: um do mod com o mesmo nome e que nao seja
         // publico dava IllegalAccessError quando o jogo o chamasse (getBlockPathType do Oh The Biomes We've Gone)
         if ((access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) == 0 && ApiIndex.isExtensionMethod(name + descriptor)) {
            access = access & ~Opcodes.ACC_PROTECTED | Opcodes.ACC_PUBLIC;
            changed[0] = true;
         }

            return new JarPatcher.PatchingMethodVisitor(super.visitMethod(access, name, descriptor, signature, exceptions), changed, context);
         }

         @Override
         public void visitEnd() {
            for (Object[] b : context.bridges) {
               writeLateBridge(super.visitMethod(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC, (String)b[0], (String)b[1], null, null), b);
            }

            super.visitEnd();
         }
      }, 0);
      return changed[0] ? writer.toByteArray() : bytes;
   }

   /** Estado da classe a ser transformada: pontes para referencias de metodo (Classe::metodo) a APIs em falta. */
   static final class ClassContext {
      String name;
      boolean isInterface;
      boolean canBridge;
      final List<Object[]> bridges = new ArrayList<>();

      /**
       * Uma lambda/referencia de metodo para uma API em falta falhava ao ligar (NoSuchMethodError no
       * LambdaMetafactory). Passa a apontar para um metodo sintetico que faz a chamada em tempo real.
       */
      Handle bridge(Handle h) {
         int tag = h.getTag();
         if (!this.canBridge || tag != Opcodes.H_INVOKEVIRTUAL && tag != Opcodes.H_INVOKEINTERFACE && tag != Opcodes.H_INVOKESTATIC) {
            return null;
         }

         int opcode = tag == Opcodes.H_INVOKESTATIC ? Opcodes.INVOKESTATIC : (tag == Opcodes.H_INVOKEINTERFACE ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL);
         Object[] late = lateLinkMethod(opcode, h.getOwner(), h.getName(), h.getDesc());
         if (late == null) {
            return null;
         }

         String bridgeName = "neobridge$late$" + this.bridges.size();
         String bridgeDesc = (String)late[0];
         this.bridges.add(new Object[]{bridgeName, bridgeDesc, h.getName(), late[1], h.getOwner()});
         return new Handle(Opcodes.H_INVOKESTATIC, this.name, bridgeName, bridgeDesc, this.isInterface);
      }
   }

   /** static R ponte(args) { return invokedynamic LateLink(args); } */
   private static void writeLateBridge(MethodVisitor mv, Object[] bridge) {
      String desc = (String)bridge[1];
      mv.visitCode();
      int slot = 0;
      for (Type arg : Type.getArgumentTypes(desc)) {
         mv.visitVarInsn(arg.getOpcode(Opcodes.ILOAD), slot);
         slot += arg.getSize();
      }

      mv.visitInvokeDynamicInsn((String)bridge[2], desc, LATE_LINK_BSM, bridge[3], Type.getObjectType((String)bridge[4]));
      mv.visitInsn(Type.getReturnType(desc).getOpcode(Opcodes.IRETURN));
      mv.visitMaxs(0, 0);
      mv.visitEnd();
   }

   // ---- CreativeModeTab(Builder) do NeoForge -> construtor vanilla de 6 argumentos ----

   private static final String TAB_BUILDER = "Lnet/minecraft/world/item/CreativeModeTab$Builder;";
   private static final String TAB_BUILDER_CTOR = "(" + TAB_BUILDER + ")V";
   private static final String TAB_VANILLA_CTOR =
      "(Lnet/minecraft/world/item/CreativeModeTab$Row;ILnet/minecraft/world/item/CreativeModeTab$Type;Lnet/minecraft/network/chat/Component;"
         + "Ljava/util/function/Supplier;Lnet/minecraft/world/item/CreativeModeTab$DisplayItemsGenerator;)V";

   /**
    * Abas com classe propria chamam super(builder), que so o NeoForge tem. O builder fica numa variavel, os 6 valores
    * vao para o construtor vanilla (tornado acessivel pelo access widener) e no fim copiam-se as opcoes do builder.
    */
   static byte[] adaptCreativeTabConstructor(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      if (!TAB.equals(node.superName)) {
         return bytes;
      }

      String[][] getters = {
         {"creativeTabRow", "Lnet/minecraft/world/item/CreativeModeTab$Row;"},
         {"creativeTabColumn", "I"},
         {"creativeTabType", "Lnet/minecraft/world/item/CreativeModeTab$Type;"},
         {"creativeTabName", "Lnet/minecraft/network/chat/Component;"},
         {"creativeTabIcon", "Ljava/util/function/Supplier;"},
         {"creativeTabItems", "Lnet/minecraft/world/item/CreativeModeTab$DisplayItemsGenerator;"}
      };
      boolean changed = false;
      for (MethodNode method : node.methods) {
         if (!"<init>".equals(method.name)) {
            continue;
         }

         for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESPECIAL && TAB.equals(call.owner)
               && "<init>".equals(call.name) && TAB_BUILDER_CTOR.equals(call.desc)) {
               int tmp = method.maxLocals++;
               org.objectweb.asm.tree.InsnList before = new org.objectweb.asm.tree.InsnList();
               before.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ASTORE, tmp));
               for (String[] g : getters) {
                  before.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, tmp));
                  before.add(new MethodInsnNode(Opcodes.INVOKESTATIC, STATICS, g[0], "(" + TAB_BUILDER + ")" + g[1], false));
               }

               method.instructions.insertBefore(call, before);
               call.desc = TAB_VANILLA_CTOR;
               org.objectweb.asm.tree.InsnList after = new org.objectweb.asm.tree.InsnList();
               after.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, 0));
               after.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, tmp));
               after.add(new MethodInsnNode(Opcodes.INVOKESTATIC, STATICS, "creativeTabFlags", "(L" + TAB + ";" + TAB_BUILDER + ")V", false));
               method.instructions.insert(call, after);
               ADAPTED.get()[0]++;
               changed = true;
            }
         }
      }

      if (!changed) {
         return bytes;
      }

      ClassWriter writer = new ClassWriter(1);
      node.accept(writer);
      return writer.toByteArray();
   }

   private static boolean mayUseConstructorRedirects(byte[] bytes) {
      String text = new String(bytes, StandardCharsets.ISO_8859_1);

      for (JarPatcher.Target t : CONSTRUCTOR_REDIRECTS.keySet()) {
         if (text.contains(t.owner())) {
            return true;
         }
      }

      return false;
   }

   private static final String SHADER = "net/minecraft/client/renderer/ShaderInstance";
   private static final String SHADER_NEOFORGE_CTOR =
      "(Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/VertexFormat;)V";
   private static final String SHADER_VANILLA_CTOR = "(Lnet/minecraft/server/packs/resources/ResourceProvider;Ljava/lang/String;Lcom/mojang/blaze3d/vertex/VertexFormat;)V";

   static byte[] redirectConstructors(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      boolean changed = false;

      for (MethodNode method : node.methods) {
         for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == 183 && "<init>".equals(call.name)) {
               JarPatcher.Target to = CONSTRUCTOR_REDIRECTS.get(new JarPatcher.Target(call.owner, call.name, call.desc));
               if (to != null) {
                  TypeInsnNode newInsn = findMatchingNew(call);
                  if (newInsn != null && newInsn.getNext() instanceof InsnNode dup && dup.getOpcode() == 89) {
                     method.instructions.remove(dup);
                     method.instructions.remove(newInsn);
                     String factoryDesc = call.desc.substring(0, call.desc.lastIndexOf(41) + 1) + "L" + call.owner + ";";
                     method.instructions.set(call, new MethodInsnNode(184, to.owner(), to.name(), factoryDesc, false));
                     changed = true;
                  } else if (KEY_MAPPING.equals(call.owner)) {
                     adaptKeyMappingSuper(method, call);
                     changed = true;
                  } else if (SHADER.equals(call.owner) && SHADER_NEOFORGE_CTOR.equals(call.desc)) {
                     // super(provider, ResourceLocation, format) numa subclasse (o CCShaderInstance do CodeChickenLib): o
                     // construtor vanilla recebe o nome em texto, e o ShaderInstanceNamespaceMixin aceita o namespace.
                     // [provider, location, format] -> [provider, location.toString(), format]
                     method.instructions.insertBefore(call, new InsnNode(Opcodes.SWAP));
                     method.instructions.insertBefore(call, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "net/minecraft/resources/ResourceLocation", "toString", "()Ljava/lang/String;", false));
                     method.instructions.insertBefore(call, new InsnNode(Opcodes.SWAP));
                     call.desc = SHADER_VANILLA_CTOR;
                     changed = true;
                  } else {
                     NeoBridge.LOG
                        .warn("Construtor {}{} em {}.{} com formato inesperado; nao redirecionado", new Object[]{call.owner, call.desc, node.name, method.name});
                  }
               }
            }
         }
      }

      if (!changed) {
         return bytes;
      } else {
         ClassWriter writer = new ClassWriter(1);
         node.accept(writer);
         return writer.toByteArray();
      }
   }

   /**
    * super(...) de uma subclasse de KeyMapping com um construtor do NeoForge (MekKeyBinding do Mekanism): os argumentos a
    * mais vao para variaveis locais, sobra o construtor vanilla (nome, tipo, tecla, categoria) e o contexto fica guardado.
    */
   private static void adaptKeyMappingSuper(MethodNode method, MethodInsnNode call) {
      String key = "com/mojang/blaze3d/platform/InputConstants$Key";
      Type[] args = Type.getArgumentTypes(call.desc);
      int[] slots = new int[args.length];
      int next = method.maxLocals;
      for (int i = args.length - 1; i >= 1; i--) {
         slots[i] = next;
         next += args[i].getSize();
         method.instructions.insertBefore(call, new org.objectweb.asm.tree.VarInsnNode(args[i].getOpcode(Opcodes.ISTORE), slots[i]));
      }

      boolean hasKey = args[args.length - 2].getSort() == Type.OBJECT && args[args.length - 2].getInternalName().equals(key);
      if (hasKey) {
         int k = slots[args.length - 2];
         method.instructions.insertBefore(call, new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, k));
         method.instructions.insertBefore(call, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, key, "getType", "()Lcom/mojang/blaze3d/platform/InputConstants$Type;", false));
         method.instructions.insertBefore(call, new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, k));
         method.instructions.insertBefore(call, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, key, "getValue", "()I", false));
      } else {
         method.instructions.insertBefore(call, new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, slots[args.length - 3]));
         method.instructions.insertBefore(call, new org.objectweb.asm.tree.VarInsnNode(Opcodes.ILOAD, slots[args.length - 2]));
      }

      method.instructions.insertBefore(call, new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, slots[args.length - 1]));
      call.desc = "(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V";
      org.objectweb.asm.tree.InsnList after = new org.objectweb.asm.tree.InsnList();
      after.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, 0));
      after.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, slots[1]));
      after.add(new MethodInsnNode(Opcodes.INVOKESTATIC, KEY_COMPAT, "setKeyConflictContext", "(Lnet/minecraft/client/KeyMapping;Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;)V", false));
      method.instructions.insert(call, after);
      method.maxLocals = next;
   }

   private static TypeInsnNode findMatchingNew(MethodInsnNode call) {
      int depth = 0;

      for (AbstractInsnNode cur = call.getPrevious(); cur != null; cur = cur.getPrevious()) {
         if (cur instanceof FrameNode) {
            return null;
         }

         if (cur instanceof MethodInsnNode m && m.getOpcode() == 183 && "<init>".equals(m.name) && m.owner.equals(call.owner)) {
            depth++;
         } else if (cur instanceof TypeInsnNode t && t.getOpcode() == 187 && t.desc.equals(call.owner)) {
            if (depth == 0) {
               return t;
            }

            depth--;
         }
      }

      return null;
   }

   private static final Map<String, java.util.Optional<Boolean>> PROVIDED_SHAPE = new java.util.concurrent.ConcurrentHashMap<>();

   /** Referencias de metodo (Ingredient::isSimple) tambem passam pelos REDIRECTS. */
   static Handle redirectHandle(Handle h) {
      int tag = h.getTag();
      if (tag != Opcodes.H_INVOKEVIRTUAL && tag != Opcodes.H_INVOKEINTERFACE && tag != Opcodes.H_INVOKESTATIC) {
         return h;
      }

      JarPatcher.Target key = findInHierarchy(REDIRECTS, h.getOwner(), h.getName(), h.getDesc());
      JarPatcher.Target to = key == null ? null : REDIRECTS.get(key);
      if (to == null) {
         return h;
      }

      String desc = to.desc() != null ? to.desc() : (tag == Opcodes.H_INVOKESTATIC ? h.getDesc() : "(L" + key.owner() + ";" + h.getDesc().substring(1));
      return new Handle(Opcodes.H_INVOKESTATIC, to.owner(), to.name(), desc, false);
   }

   static Handle fixHandleShape(Handle h) {
      Boolean itf = providedInterface(h.getOwner());
      if (itf == null || itf == h.isInterface() || h.getTag() > Opcodes.H_INVOKEINTERFACE || h.getTag() < Opcodes.H_INVOKEVIRTUAL) {
         return h;
      }

      int tag = h.getTag();
      if (tag == Opcodes.H_INVOKEVIRTUAL && itf) {
         tag = Opcodes.H_INVOKEINTERFACE;
      } else if (tag == Opcodes.H_INVOKEINTERFACE && !itf) {
         tag = Opcodes.H_INVOKEVIRTUAL;
      }

      return new Handle(tag, h.getOwner(), h.getName(), h.getDesc(), itf);
   }

   /** Se a classe NeoForge fornecida pelo NeoBridge e interface; null quando nao e nossa. */
   static Boolean providedInterface(String owner) {
      if (!owner.startsWith("net/neoforged/")) {
         return null;
      }

      return PROVIDED_SHAPE.computeIfAbsent(owner, o -> {
         // no jar de producao as classes do shim estao relocadas (Relocation)
         try (InputStream in = Relocation.resource(JarPatcher.class.getClassLoader(), o)) {
            return in == null ? java.util.Optional.empty() : java.util.Optional.of((new ClassReader(in.readAllBytes()).getAccess() & Opcodes.ACC_INTERFACE) != 0);
         } catch (IOException e) {
            return java.util.Optional.empty();
         }
      }).orElse(null);
   }

   public static Set<String> findMissingApis(Path jarPath, Predicate<String> isProvided) throws IOException {
      final Set<String> missing = new TreeSet<>();
      Remapper collector = new Remapper() {
         public String map(String internalName) {
            if (internalName.startsWith("net/neoforged/") && !isProvided.test(internalName)) {
               missing.add(internalName.replace('/', '.'));
            }

            return internalName;
         }
      };

      try (JarFile jar = new JarFile(jarPath.toFile())) {
         Enumeration<JarEntry> entries = jar.entries();

         while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            if (entry.getName().endsWith(".class") && !entry.getName().startsWith("META-INF/")) {
               try (InputStream in = jar.getInputStream(entry)) {
                  // o ClassRemapper so visita o codigo dos metodos se o visitor de baixo devolver um MethodVisitor:
                  // sem isto, classes usadas so dentro do codigo (new X(), X.metodo()) nunca eram detetadas
                  new ClassReader(in.readAllBytes()).accept(new ClassRemapper(new ClassVisitor(Opcodes.ASM9) {
                     @Override
                     public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                        return new MethodVisitor(Opcodes.ASM9) {
                        };
                     }
                  }, collector), 4);
               }
            }
         }
      }

      return missing;
   }

   static byte[] stripRefmap(byte[] json) {
      JsonElement root = JsonParser.parseString(new String(json, StandardCharsets.UTF_8));
      return root.isJsonObject() && root.getAsJsonObject().remove("refmap") != null ? root.toString().getBytes(StandardCharsets.UTF_8) : json;
   }

   /** Os ficheiros que assinam o jar. Depois de mexermos nas classes a assinatura deixa de bater certo, e o jogo
    * recusa-se a ler o mod com um SecurityException: tem de sair. Tambem e usado pelo ForgeJars. */
   public static boolean isSignatureFile(String name) {
      return name.startsWith("META-INF/") && name.indexOf(47, 9) < 0
         ? name.endsWith(".SF") || name.endsWith(".RSA") || name.endsWith(".DSA") || name.endsWith(".EC")
         : false;
   }

   private static final class PatchingMethodVisitor extends MethodVisitor {
      private final boolean[] changed;
      private final JarPatcher.ClassContext context;
      private Type pendingEventType;

      PatchingMethodVisitor(MethodVisitor next, boolean[] changed) {
         this(next, changed, null);
      }

      PatchingMethodVisitor(MethodVisitor next, boolean[] changed, JarPatcher.ClassContext context) {
         super(589824, next);
         this.changed = changed;
         this.context = context;
      }

      public void visitInvokeDynamicInsn(String name, String descriptor, Handle bsm, Object... bsmArgs) {
         for (int i = 0; i < bsmArgs.length; i++) {
            if (bsmArgs[i] instanceof Handle h) {
               Handle fixed = JarPatcher.redirectHandle(JarPatcher.fixHandleShape(h));
               // referencia de metodo (Classe::metodo) a uma API em falta: ponte para a resolucao em tempo real
               if (fixed == h && i == 1 && this.context != null && "java/lang/invoke/LambdaMetafactory".equals(bsm.getOwner())) {
                  Handle bridged = this.context.bridge(h);
                  if (bridged != null) {
                     fixed = bridged;
                  }
               }

               if (fixed != h) {
                  this.changed[0] = true;
                  bsmArgs[i] = fixed;
               }
            }
         }

         super.visitInvokeDynamicInsn(name, descriptor, bsm, bsmArgs);
         this.pendingEventType = null;
         if ("java/lang/invoke/LambdaMetafactory".equals(bsm.getOwner())
            && descriptor.endsWith(")Ljava/util/function/Consumer;")
            && bsmArgs.length >= 3
            && bsmArgs[2] instanceof Type instantiated) {
            Type[] args = instantiated.getArgumentTypes();
            if (args.length == 1 && args[0].getSort() == 10) {
               this.pendingEventType = args[0];
            }
         }
      }

      public void visitMethodInsn(int opcode, String owner, String mName, String mDesc, boolean isInterface) {
         Type eventType = this.pendingEventType;
         this.pendingEventType = null;
         if (eventType != null
            && opcode == 185
            && "net/neoforged/bus/api/IEventBus".equals(owner)
            && "addListener".equals(mName)
            && JarPatcher.UNTYPED_ADD_LISTENER.contains(mDesc)) {
            this.changed[0] = true;
            super.visitLdcInsn(eventType);
            String typedDesc = "(Lnet/neoforged/bus/api/IEventBus;" + mDesc.substring(1, mDesc.indexOf(41)) + "Ljava/lang/Class;)V";
            super.visitMethodInsn(184, "dev/neobridge/event/TypedListeners", "addListener", typedDesc, false);
         } else if (opcode == Opcodes.INVOKESPECIAL && "<init>".equals(mName) && JarPatcher.CTOR_ARG_ADAPTERS.containsKey(owner + mDesc)) {
            // construtor extra do NeoForge (tambem em super(...)): um helper junta os argumentos a mais e chama-se o vanilla
            String[] a = JarPatcher.CTOR_ARG_ADAPTERS.get(owner + mDesc);
            this.changed[0] = true;
            super.visitMethodInsn(Opcodes.INVOKESTATIC, a[0], a[1], a[2], false);
            super.visitMethodInsn(Opcodes.INVOKESPECIAL, owner, mName, a[3], false);
         } else if (opcode == Opcodes.INVOKESPECIAL && JarPatcher.specialPrefix(owner, mName, mDesc) instanceof String prefix) {
            // construtor/super.metodo() que o NeoForge alargou com argumentos no fim: descarta-os e chama a versao vanilla
            this.changed[0] = true;
            Type[] all = Type.getArgumentTypes(mDesc);
            int keep = Type.getArgumentTypes(prefix).length;
            for (int i = all.length - 1; i >= keep; i--) {
               super.visitInsn(all[i].getSize() == 2 ? Opcodes.POP2 : Opcodes.POP);
            }

            super.visitMethodInsn(opcode, owner, mName, prefix, isInterface);
         } else {
            JarPatcher.Target key = JarPatcher.findInHierarchy(JarPatcher.REDIRECTS, owner, mName, mDesc);
            JarPatcher.Target to = key == null ? null : JarPatcher.REDIRECTS.get(key);
            if (to != null) {
               this.changed[0] = true;
               // recetor com o tipo da chave (o ancestral), nao o da subclasse que o mod usou
               String newDesc = to.desc() != null ? to.desc() : (opcode == 184 ? mDesc : "(L" + key.owner() + ";" + mDesc.substring(1));
               super.visitMethodInsn(184, to.owner(), to.name(), newDesc, false);
            } else {
               Boolean itf = JarPatcher.providedInterface(owner);
               if (itf != null && itf != isInterface) {
                  // a API mudou entre classe e interface entre versoes do NeoForge (ex.: Lazy)
                  this.changed[0] = true;
                  if (opcode == 182 && itf) {
                     opcode = 185;
                  } else if (opcode == 185 && !itf) {
                     opcode = 182;
                  }

                  isInterface = itf;
               }

               Object[] late = JarPatcher.lateLinkMethod(opcode, owner, mName, mDesc);
               if (late != null) {
                  // API em falta: ligada em tempo real (membro real se existir, senao valor seguro)
                  this.changed[0] = true;
                  super.visitInvokeDynamicInsn(mName, (String)late[0], JarPatcher.LATE_LINK_BSM, late[1], Type.getObjectType(owner));
                  return;
               }

               super.visitMethodInsn(opcode, owner, mName, mDesc, isInterface);
            }
         }
      }

      public void visitLabel(Label label) {
         this.pendingEventType = null;
         super.visitLabel(label);
      }

      public void visitInsn(int opcode) {
         this.pendingEventType = null;
         super.visitInsn(opcode);
      }

      public void visitIntInsn(int opcode, int operand) {
         this.pendingEventType = null;
         super.visitIntInsn(opcode, operand);
      }

      public void visitVarInsn(int opcode, int varIndex) {
         this.pendingEventType = null;
         super.visitVarInsn(opcode, varIndex);
      }

      public void visitTypeInsn(int opcode, String type) {
         this.pendingEventType = null;
         super.visitTypeInsn(opcode, type);
      }

      public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
         this.pendingEventType = null;
         JarPatcher.Target fieldKey = JarPatcher.findInHierarchy(JarPatcher.FIELD_REDIRECTS, owner, name, descriptor);
         String[] redirect = fieldKey == null ? null : JarPatcher.FIELD_REDIRECTS.get(fieldKey);
         if (redirect != null) {
            boolean isStatic = opcode == Opcodes.GETSTATIC || opcode == Opcodes.PUTSTATIC;
            boolean isGet = opcode == Opcodes.GETFIELD || opcode == Opcodes.GETSTATIC;
            String method = isGet ? redirect[1] : redirect[2];
            if (method != null) {
               this.changed[0] = true;
               String receiver = isStatic ? "" : "Ljava/lang/Object;";
               String desc = isGet ? "(" + receiver + ")" + descriptor : "(" + receiver + descriptor + ")V";
               super.visitMethodInsn(Opcodes.INVOKESTATIC, redirect[0], method, desc, false);
               return;
            }
         }

         Object[] late = JarPatcher.lateLinkField(opcode, owner, name, descriptor);
         if (late != null) {
            this.changed[0] = true;
            super.visitInvokeDynamicInsn(name, (String)late[0], JarPatcher.LATE_LINK_BSM, late[1], Type.getObjectType(owner));
            return;
         }

         super.visitFieldInsn(opcode, owner, name, descriptor);
      }

      public void visitJumpInsn(int opcode, Label label) {
         this.pendingEventType = null;
         super.visitJumpInsn(opcode, label);
      }

      public void visitLdcInsn(Object value) {
         this.pendingEventType = null;
         super.visitLdcInsn(value);
      }

      public void visitIincInsn(int varIndex, int increment) {
         this.pendingEventType = null;
         super.visitIincInsn(varIndex, increment);
      }

      public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
         this.pendingEventType = null;
         super.visitTableSwitchInsn(min, max, dflt, labels);
      }

      public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
         this.pendingEventType = null;
         super.visitLookupSwitchInsn(dflt, keys, labels);
      }

      public void visitMultiANewArrayInsn(String descriptor, int numDimensions) {
         this.pendingEventType = null;
         super.visitMultiANewArrayInsn(descriptor, numDimensions);
      }
   }

   record Target(String owner, String name, String desc) {
   }
}
