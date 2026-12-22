package dev.neobridge.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.neobridge.NeoBridge;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.registry.FuelRegistry;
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
import net.neoforged.neoforge.registries.datamaps.DataMapType;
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
         register(NeoForgeDataMaps.RAID_HERO_GIFTS);
         register(NeoForgeDataMaps.PARROT_IMITATIONS);
         ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new DataMapLoader());
         // data maps por tag so se resolvem depois das tags, tanto no servidor como ao entrar no mundo
         net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register(DataMapLoader::notifyUpdated);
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
      return registries.registry(key).orElseGet(() -> {
         @SuppressWarnings("unchecked")
         Registry<R> builtin = (Registry<R>)BuiltInRegistries.REGISTRY.get(key.location());
         return builtin;
      });
   }

   @Override
   public ResourceLocation getFabricId() {
      return ResourceLocation.fromNamespaceAndPath("neobridge", "data_maps");
   }

   @Override
   public java.util.Collection<ResourceLocation> getFabricDependencies() {
      return java.util.List.of(net.fabricmc.fabric.api.resource.ResourceReloadListenerKeys.TAGS);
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
               if (raw.isJsonObject() && raw.getAsJsonObject().has("value")) {
                  raw = raw.getAsJsonObject().get("value");
               }

               Object value = type.codec().parse(JsonOps.INSTANCE, raw).getOrThrow();
               if (e.getKey().startsWith("#")) {
                  values.tags.put(ResourceLocation.parse(e.getKey().substring(1)), value);
               } else {
                  values.direct.put(ResourceLocation.parse(e.getKey()), value);
               }
            }
         }

         if (json.has("remove")) {
            for (JsonElement r : json.getAsJsonArray("remove")) {
               String key = r.isJsonObject() ? r.getAsJsonObject().get("key").getAsString() : r.getAsString();
               if (key.startsWith("#")) {
                  values.tags.remove(ResourceLocation.parse(key.substring(1)));
               } else {
                  values.direct.remove(ResourceLocation.parse(key));
               }
            }
         }
      }

      return values;
   }

   @SuppressWarnings("unchecked")
   public static <R, T> T get(DataMapType<R, T> type, Holder<R> holder) {
      DataMapLoader.Values values = VALUES.get(type);
      if (values == null || holder == null) {
         return null;
      }

      ResourceLocation id = holder.unwrapKey().map(ResourceKey::location).orElse(null);
      Object direct = id == null ? null : values.direct.get(id);
      if (direct != null) {
         return (T)direct;
      }

      for (Map.Entry<ResourceLocation, Object> tag : values.tags.entrySet()) {
         if (holder.is(TagKey.create(type.registryKey(), tag.getKey()))) {
            return (T)tag.getValue();
         }
      }

      return null;
   }

   @SuppressWarnings("unchecked")
   public static <R, T> T getData(Object registry, DataMapType<R, T> type, ResourceKey<R> key) {
      Registry<R> reg = (Registry<R>)registry;
      return reg.getHolder(key).map(h -> get(type, (Holder<R>)h)).orElse(null);
   }

   @SuppressWarnings("unchecked")
   public static <R, T> Map<ResourceKey<R>, T> getDataMap(Object registry, DataMapType<R, T> type) {
      Registry<R> reg = (Registry<R>)registry;
      Map<ResourceKey<R>, T> out = new HashMap<>();
      reg.holders().forEach(h -> {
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
      BuiltInRegistries.ITEM.holders().forEach(h -> {
         Compostable compost = get(NeoForgeDataMaps.COMPOSTABLES, h);
         if (compost != null) {
            ComposterBlock.COMPOSTABLES.put(h.value(), compost.chance());
         }

         FurnaceFuel fuel = get(NeoForgeDataMaps.FURNACE_FUELS, h);
         if (fuel != null) {
            // a fornalha vanilla grava o tempo como short (o Create da 2^31 ao bolo de blaze criativo)
            FuelRegistry.INSTANCE.add(h.value(), Math.min(fuel.burnTime(), Short.MAX_VALUE));
         }
      });
   }

   private static final class Values {
      final Map<ResourceLocation, Object> direct = new HashMap<>();
      final Map<ResourceLocation, Object> tags = new LinkedHashMap<>();
   }
}
