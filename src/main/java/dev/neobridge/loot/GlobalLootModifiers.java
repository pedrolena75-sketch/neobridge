package dev.neobridge.loot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.neobridge.NeoBridge;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.io.Reader;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

/**
 * Global Loot Modifiers do NeoForge: carregados de data/neoforge/loot_modifiers/global_loot_modifiers.json e
 * aplicados no fim de cada LootTable.getRandomItems (ver LootTableMixin).
 */
public final class GlobalLootModifiers implements SimpleSynchronousResourceReloadListener {
   private static final ResourceLocation INDEX = ResourceLocation.fromNamespaceAndPath("neoforge", "loot_modifiers/global_loot_modifiers.json");
   private static volatile List<IGlobalLootModifier> modifiers = List.of();
   /** O JSON ja lido mas ainda por interpretar: os registos do datapack so existem no primeiro loot (ver parse). */
   private static volatile Map<ResourceLocation, JsonElement> pending = Map.of();
   private static volatile Map<LootTable, ResourceLocation> tableIds = Map.of();
   private static final ThreadLocal<ResourceLocation> CURRENT = new ThreadLocal<>();

   private GlobalLootModifiers() {
   }

   public static void install() {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("neoforge", "loot_table_id");
      if (!BuiltInRegistries.LOOT_CONDITION_TYPE.containsKey(id)) {
         Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, id, LootTableIdCondition.LOOT_TABLE_ID);
      }

      ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new GlobalLootModifiers());
      LootTableEvents.REPLACE.register((key, original, source, registries) -> announce(key.location(), original));
      LootTableEvents.ALL_LOADED.register((resourceManager, registry) -> {
         Map<LootTable, ResourceLocation> ids = new IdentityHashMap<>();
         registry.holders().forEach(h -> ids.put(h.value(), h.key().location()));
         tableIds = ids;
      });
   }

   @Override
   public ResourceLocation getFabricId() {
      return ResourceLocation.fromNamespaceAndPath("neobridge", "global_loot_modifiers");
   }

   @Override
   public void onResourceManagerReload(ResourceManager manager) {
      Set<ResourceLocation> entries = new LinkedHashSet<>();
      try {
         for (Resource resource : manager.getResourceStack(INDEX)) {
            try (Reader reader = resource.openAsReader()) {
               JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
               if (json.has("replace") && json.get("replace").getAsBoolean()) {
                  entries.clear();
               }

               for (JsonElement e : json.getAsJsonArray("entries")) {
                  entries.add(ResourceLocation.parse(e.getAsString()));
               }
            }
         }
      } catch (Exception e) {
         NeoBridge.LOG.error("Falha ao ler global_loot_modifiers.json", e);
      }

      Map<ResourceLocation, JsonElement> raw = new LinkedHashMap<>();
      List<ResourceLocation> foreign = new ArrayList<>();
      for (ResourceLocation id : entries) {
         ResourceLocation file = id.withPath(p -> "loot_modifiers/" + p + ".json");
         manager.getResource(file).ifPresent(resource -> {
            try (Reader reader = resource.openAsReader()) {
               JsonElement json = JsonParser.parseReader(reader);
               // Mods Fabric com o seu proprio sistema de loot modifiers (Porting Lib, Actually Additions) usam este mesmo
               // indice: um tipo que nenhum mod NeoForge registou e deles, e aplicam-no eles. Nao e um erro.
               if (!isNeoBridgeType(json)) {
                  foreign.add(id);
                  return;
               }

               raw.put(id, json);
            } catch (Exception e) {
               NeoBridge.LOG.error("Global loot modifier {} ilegivel", id, e);
            }
         });
      }

      modifiers = List.of();
      pending = Map.copyOf(raw);
      if (!raw.isEmpty()) {
         NeoBridge.LOG.info("{} global loot modifier(s) do NeoForge encontrado(s)", raw.size());
      }

      if (!foreign.isEmpty()) {
         NeoBridge.LOG.debug("Global loot modifiers de outros sistemas (mods Fabric), que ficam para eles: {}", foreign);
      }
   }

   private static boolean isNeoBridgeType(JsonElement json) {
      if (!json.isJsonObject() || !json.getAsJsonObject().has("type")) {
         // sem tipo o codec da o erro certo
         return true;
      }

      ResourceLocation type = ResourceLocation.tryParse(json.getAsJsonObject().get("type").getAsString());
      return type == null || net.neoforged.neoforge.registries.NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.containsKey(type);
   }

   public static ResourceLocation currentTableId() {
      return CURRENT.get();
   }

   /**
    * Le os modifiers agora, com os registos que o LootContext traz. Em 1.21.1 os encantamentos sao um registo de
    * datapack e no reload dos recursos ainda nao existem: um modifier com match_tool de silk touch ou de fortune nao se
    * conseguia ler la, e os seus drops nunca aconteciam.
    */
   private static synchronized List<IGlobalLootModifier> parse(LootContext context) {
      Map<ResourceLocation, JsonElement> raw = pending;
      if (raw.isEmpty()) {
         return modifiers;
      }

      RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, context.getLevel().registryAccess());
      List<IGlobalLootModifier> loaded = new ArrayList<>();
      for (Map.Entry<ResourceLocation, JsonElement> e : raw.entrySet()) {
         try {
            loaded.add(IGlobalLootModifier.DIRECT_CODEC.parse(ops, e.getValue()).getOrThrow());
         } catch (Exception ex) {
            NeoBridge.LOG.error("Global loot modifier {} invalido", e.getKey(), ex);
         }
      }

      List<IGlobalLootModifier> result = List.copyOf(loaded);
      modifiers = result;
      pending = Map.of();
      NeoBridge.LOG.info("{} global loot modifier(s) do NeoForge carregado(s)", result.size());
      return result;
   }

   public static ObjectArrayList<ItemStack> apply(LootTable table, ObjectArrayList<ItemStack> loot, LootContext context) {
      List<IGlobalLootModifier> list = pending.isEmpty() ? modifiers : parse(context);
      if (list.isEmpty()) {
         return loot;
      }

      ResourceLocation previous = CURRENT.get();
      CURRENT.set(tableIds.get(table));
      try {
         for (IGlobalLootModifier modifier : list) {
            loot = modifier.apply(loot, context);
         }
      } finally {
         CURRENT.set(previous);
      }

      return loot;
   }

   /** O LootTableLoadEvent, tabela a tabela, enquanto os datapacks sao lidos. Cancelar deixa a tabela vazia. */
   private static LootTable announce(ResourceLocation id, LootTable table) {
      if (!((dev.neobridge.event.BridgeEventBus)net.neoforged.neoforge.common.NeoForge.EVENT_BUS).hasListeners(net.neoforged.neoforge.event.LootTableLoadEvent.class)) {
         return null;
      }

      var event = net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.LootTableLoadEvent(id, table));
      LootTable result = event.isCanceled() ? LootTable.EMPTY : event.getTable();
      return result == table ? null : result;
   }
}
