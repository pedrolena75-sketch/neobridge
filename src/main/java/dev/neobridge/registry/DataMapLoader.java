package dev.neobridge.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.neobridge.NeoBridge;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.ComposterBlock;
import net.neoforged.neoforge.registries.datamaps.AdvancedDataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapValueRemover;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * Data maps do NeoForge: le data/&lt;ns&gt;/data_maps/&lt;registro&gt;/&lt;nome&gt;.json de todos os datapacks e guarda os
 * valores por chave/tag. Os data maps nativos (compostaveis, combustiveis) sao aplicados ao jogo vanilla/Fabric.
 */
public final class DataMapLoader implements SimpleSynchronousResourceReloadListener {
   private static final Map<ResourceLocation, DataMapType<?, ?>> TYPES = new LinkedHashMap<>();
   private static final Map<DataMapType<?, ?>, DataMapLoader.Values> VALUES = new ConcurrentHashMap<>();
   private static boolean installed;

   private DataMapLoader() {
   }

   public static synchronized void register(DataMapType<?, ?> type) {
      TYPES.put(type.id(), type);
   }

   public static synchronized void install() {
      if (!installed) {
         installed = true;
         register(NeoForgeDataMaps.COMPOSTABLES);
         register(NeoForgeDataMaps.FURNACE_FUELS);
         register(NeoForgeDataMaps.OXIDIZABLES);
         register(NeoForgeDataMaps.WAXABLES);
         register(NeoForgeDataMaps.MONSTER_ROOM_MOBS);
         register(NeoForgeDataMaps.RAID_HERO_GIFTS);
         register(NeoForgeDataMaps.PARROT_IMITATIONS);
         register(NeoForgeDataMaps.VIBRATION_FREQUENCIES);
         register(NeoForgeDataMaps.VILLAGER_TYPES);
         ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new DataMapLoader());
         // data maps por tag so se resolvem depois das tags, tanto no servidor como ao entrar no mundo
         net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register(DataMapLoader::notifyUpdated);
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.common.DataMapHooks::onDataMapsUpdated);
         net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.common.MonsterRoomHooks::onDataMapsUpdated);
      }
   }

   private static void notifyUpdated(net.minecraft.core.RegistryAccess registries, boolean client) {
      java.util.Set<ResourceKey<?>> done = new java.util.HashSet<>();
      for (DataMapType<?, ?> type : List.copyOf(TYPES.values())) {
         if (done.add(type.registryKey())) {
            Registry<?> registry = lookup(registries, type.registryKey());
            if (registry != null) {
               net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                  new net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent(
                     registries,
                     registry,
                     client
                        ? net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent.UpdateCause.CLIENT_SYNC
                        : net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD
                  )
               );
            }
         }
      }
   }

   private static <R> Registry<R> lookup(net.minecraft.core.RegistryAccess registries, ResourceKey<? extends Registry<R>> key) {
      return registries.<R>lookup(key).orElseGet(() -> {
         @SuppressWarnings("unchecked")
         Registry<R> builtin = (Registry<R>)BuiltInRegistries.REGISTRY.getValue(key.location());
         return builtin;
      });
   }

   @Override
   public ResourceLocation getFabricId() {
      return ResourceLocation.fromNamespaceAndPath("neobridge", "data_maps");
   }

   @Override
   public java.util.Collection<ResourceLocation> getFabricDependencies() {
      // A chave TAGS saiu do ResourceReloadListenerKeys da Fabric API no 1.21.4 (so ficaram SOUNDS, FONTS,
      // MODELS, LANGUAGES, TEXTURES, RECIPES, ADVANCEMENTS e FUNCTIONS). Sem chave por onde esperar, nao
      // declaramos dependencia nenhuma.
      return java.util.List.of();
   }

   @Override
   public void onResourceManagerReload(ResourceManager manager) {
      VALUES.clear();
      for (DataMapType<?, ?> type : List.copyOf(TYPES.values())) {
         try {
            VALUES.put(type, load(manager, type));
         } catch (Exception e) {
            NeoBridge.LOG.error("Falha ao carregar data map {}", type.id(), e);
         }
      }

      applyBuiltins();
   }

   private static DataMapLoader.Values load(ResourceManager manager, DataMapType<?, ?> type) throws Exception {
      ResourceLocation reg = type.registryKey().location();
      String folder = reg.getNamespace().equals("minecraft") ? reg.getPath() : reg.getNamespace() + "/" + reg.getPath();
      ResourceLocation file = ResourceLocation.fromNamespaceAndPath(type.id().getNamespace(), "data_maps/" + folder + "/" + type.id().getPath() + ".json");
      DataMapLoader.Values values = new DataMapLoader.Values();

      for (Resource resource : manager.getResourceStack(file)) {
         JsonObject json;
         try (Reader reader = resource.openAsReader()) {
            json = JsonParser.parseReader(reader).getAsJsonObject();
         }

         if (json.has("replace") && json.get("replace").getAsBoolean()) {
            values.direct.clear();
            values.tags.clear();
         }

         if (json.has("values")) {
            for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("values").entrySet()) {
               JsonElement raw = e.getValue();
               boolean replace = false;
               if (raw.isJsonObject() && raw.getAsJsonObject().has("value")) {
                  replace = raw.getAsJsonObject().has("replace") && raw.getAsJsonObject().get("replace").getAsBoolean();
                  raw = raw.getAsJsonObject().get("value");
               }

               Object value = type.codec().parse(JsonOps.INSTANCE, raw).getOrThrow();
               boolean tag = e.getKey().startsWith("#");
               ResourceLocation key = ResourceLocation.parse(tag ? e.getKey().substring(1) : e.getKey());
               Map<ResourceLocation, Object> target = tag ? values.tags : values.direct;
               Object old = replace ? null : target.get(key);
               target.put(key, old == null ? value : merge(type, source(type, tag, key), old, source(type, tag, key), value));
            }
         }

         if (json.has("remove")) {
            // lista de chaves, lista de {"key", "remover"}, ou objeto chave -> remover
            JsonElement remove = json.get("remove");
            if (remove.isJsonObject()) {
               for (Map.Entry<String, JsonElement> e : remove.getAsJsonObject().entrySet()) {
                  remove(type, values, e.getKey(), e.getValue());
               }
            } else {
               for (JsonElement r : remove.getAsJsonArray()) {
                  if (r.isJsonObject()) {
                     remove(type, values, r.getAsJsonObject().get("key").getAsString(), r.getAsJsonObject().get("remover"));
                  } else {
                     remove(type, values, r.getAsString(), null);
                  }
               }
            }
         }
      }

      return values;
   }

   private static Either<TagKey<?>, ResourceKey<?>> source(DataMapType<?, ?> type, boolean tag, ResourceLocation key) {
      return tag ? Either.left(TagKey.create(type.registryKey(), key)) : Either.right(ResourceKey.create(type.registryKey(), key));
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static Object merge(DataMapType<?, ?> type, Either first, Object firstValue, Either second, Object secondValue) {
      return type instanceof AdvancedDataMapType advanced
         ? advanced.merger().merge(BuiltInRegistries.REGISTRY.getValue(type.registryKey().location()), first, firstValue, second, secondValue)
         : secondValue;
   }

   // shortcut: o remover so atua sobre a mesma chave ou etiqueta que deu o valor, nao sobre um elemento que o recebeu por etiqueta;
   // passar a resolver elemento a elemento se algum datapack precisar disso.
   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void remove(DataMapType<?, ?> type, DataMapLoader.Values values, String rawKey, JsonElement rawRemover) {
      boolean tag = rawKey.startsWith("#");
      ResourceLocation key = ResourceLocation.parse(tag ? rawKey.substring(1) : rawKey);
      Map<ResourceLocation, Object> target = tag ? values.tags : values.direct;
      Object old = target.get(key);
      if (old != null && rawRemover != null && type instanceof AdvancedDataMapType advanced) {
         DataMapValueRemover remover = (DataMapValueRemover)((Codec<?>)advanced.remover()).parse(JsonOps.INSTANCE, rawRemover).getOrThrow();
         Registry registry = BuiltInRegistries.REGISTRY.getValue(type.registryKey().location());
         Object left = remover.remove(old, registry, source(type, tag, key), tag || registry == null ? null : registry.getValue(key)).orElse(null);
         if (left != null) {
            target.put(key, left);
            return;
         }
      }
      target.remove(key);
   }

   @SuppressWarnings("unchecked")
   public static <R, T> T get(DataMapType<R, T> type, Holder<R> holder) {
      DataMapLoader.Values values = VALUES.get(type);
      if (values == null || holder == null) {
         return null;
      }

      ResourceLocation id = holder.unwrapKey().map(ResourceKey::location).orElse(null);
      Object direct = id == null ? null : values.direct.get(id);
      if (direct != null && !(type instanceof AdvancedDataMapType)) {
         return (T)direct;
      }

      Object found = null;
      Either<TagKey<?>, ResourceKey<?>> foundIn = null;
      for (Map.Entry<ResourceLocation, Object> tag : values.tags.entrySet()) {
         if (holder.is(TagKey.create(type.registryKey(), tag.getKey()))) {
            if (!(type instanceof AdvancedDataMapType)) {
               return (T)tag.getValue();
            }
            Either<TagKey<?>, ResourceKey<?>> source = source(type, true, tag.getKey());
            found = found == null ? tag.getValue() : merge(type, foundIn, found, source, tag.getValue());
            foundIn = source;
         }
      }

      return (T)(direct == null || found == null ? direct == null ? found : direct : merge(type, foundIn, found, source(type, false, id), direct));
   }

   @SuppressWarnings("unchecked")
   public static <R, T> T getData(Object registry, DataMapType<R, T> type, ResourceKey<R> key) {
      Registry<R> reg = (Registry<R>)registry;
      return reg.get(key).map(h -> get(type, (Holder<R>)h)).orElse(null);
   }

   @SuppressWarnings("unchecked")
   public static <R, T> Map<ResourceKey<R>, T> getDataMap(Object registry, DataMapType<R, T> type) {
      Registry<R> reg = (Registry<R>)registry;
      Map<ResourceKey<R>, T> out = new HashMap<>();
      reg.listElements().forEach(h -> {
         T value = get(type, (Holder<R>)h);
         if (value != null) {
            out.put(h.key(), value);
         }
      });
      return out;
   }

   public static Object holderData(Holder<?> holder, DataMapType<?, ?> type) {
      return getUnchecked(type, holder);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static Object getUnchecked(DataMapType type, Holder holder) {
      return get(type, holder);
   }

   public static Object registryData(Object registry, DataMapType<?, ?> type, ResourceKey<?> key) {
      return getDataUnchecked(registry, type, key);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static Object getDataUnchecked(Object registry, DataMapType type, ResourceKey key) {
      return getData(registry, type, key);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   public static Map registryDataMap(Object registry, DataMapType type) {
      return getDataMap(registry, type);
   }

   private static void applyBuiltins() {
      BuiltInRegistries.ITEM.listElements().forEach(h -> {
         Compostable compost = get(NeoForgeDataMaps.COMPOSTABLES, h);
         if (compost != null) {
            ComposterBlock.COMPOSTABLES.put(h.value(), compost.chance());
         }
         // o furnace_fuels le-se na hora, no FuelValuesMixin
      });
   }

   private static final class Values {
      final Map<ResourceLocation, Object> direct = new HashMap<>();
      final Map<ResourceLocation, Object> tags = new LinkedHashMap<>();
   }
}
