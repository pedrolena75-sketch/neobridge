package dev.neobridge.bridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.loader.LoadedJar;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Le os biome modifiers (data/&lt;ns&gt;/neoforge/biome_modifier/*.json) dos mods NeoForge e cria as modificacoes
 * equivalentes na API de biomas do Fabric: adicionar/remover features (minerios, estruturas pequenas) e spawns.
 */
public final class BiomeModifierBridge {
   private BiomeModifierBridge() {
   }

   public static void install() {
      int count = scan("biome_modifier", BiomeModifierBridge::apply);
      if (count > 0) {
         NeoBridge.LOG.info("{} biome modifier(s) do NeoForge traduzido(s) para a API de biomas do Fabric", count);
      }

      scan("structure_modifier", (id, json) -> WorldModifiers.STRUCTURES.put(id, json) == null);
   }

   private static int scan(String folder, java.util.function.BiPredicate<ResourceLocation, JsonObject> use) {
      int count = 0;
      for (LoadedJar jar : NeoBridge.jars()) {
         if (!jar.scanned().hasResources() || jar.scanned().mods().stream().allMatch(m -> NeoModManager.isDisabled(m.modId()))) {
            continue;
         }

         try {
            Path data = jar.root().resolve("data");
            if (!Files.isDirectory(data)) {
               continue;
            }

            try (Stream<Path> namespaces = Files.list(data)) {
               for (Path ns : namespaces.toList()) {
                  Path dir = ns.resolve("neoforge").resolve(folder);
                  if (!Files.isDirectory(dir)) {
                     continue;
                  }

                  try (Stream<Path> files = Files.walk(dir)) {
                     for (Path file : files.filter(f -> f.toString().endsWith(".json")).toList()) {
                        String rel = dir.relativize(file).toString().replace('\\', '/').replaceAll("\\.json$", "");
                        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(ns.getFileName().toString().replace("/", ""), rel);
                        try (Reader reader = Files.newBufferedReader(file)) {
                           JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                           if (conditionsMet(json) && use.test(id, json)) {
                              count++;
                           }
                        } catch (Exception e) {
                           NeoBridge.LOG.warn("{} {} ignorado: {}", folder, id, e.toString());
                        }
                     }
                  }
               }
            }
         } catch (Exception e) {
            NeoBridge.LOG.error("Falha ao ler os {} de {}", folder, jar.runtimeJar().getFileName(), e);
         }
      }

      return count;
   }

   private static boolean conditionsMet(JsonObject json) {
      JsonElement conditions = json.get(ConditionalOps.DEFAULT_CONDITIONS_KEY);
      return conditions == null
         || ICondition.LIST_CODEC.parse(JsonOps.INSTANCE, conditions).getOrThrow().stream().allMatch(c -> c.test(GameEventBridge.reloadConditions));
   }

   private static boolean apply(ResourceLocation id, JsonObject json) {
      String type = json.get("type").getAsString();
      ResourceLocation fabricId = ResourceLocation.fromNamespaceAndPath("neobridge", id.getNamespace() + "/" + id.getPath());
      switch (type) {
         case "neoforge:add_features" -> {
            Predicate<BiomeSelectionContext> biomes = biomes(json.get("biomes"));
            List<ResourceLocation> features = ids(json.get("features"));
            GenerationStep.Decoration step = decoration(json.get("step").getAsString());
            BiomeModifications.create(fabricId).add(ModificationPhase.ADDITIONS, biomes, (sel, ctx) -> {
               for (ResourceLocation f : features) {
                  try {
                     ctx.getGenerationSettings().addFeature(step, ResourceKey.create(Registries.PLACED_FEATURE, f));
                  } catch (IllegalArgumentException e) {
                     // feature de um datapack que nao carregou: ignorar em vez de impedir o mundo de abrir
                     NeoBridge.LOG.warn("Biome modifier {}: feature {} inexistente, ignorada", id, f);
                  }
               }
            });
            return true;
         }
         case "neoforge:remove_features" -> {
            Predicate<BiomeSelectionContext> biomes = biomes(json.get("biomes"));
            List<ResourceLocation> features = ids(json.get("features"));
            List<GenerationStep.Decoration> steps = new ArrayList<>();
            if (json.has("steps")) {
               JsonElement s = json.get("steps");
               if (s.isJsonArray()) {
                  s.getAsJsonArray().forEach(e -> steps.add(decoration(e.getAsString())));
               } else {
                  steps.add(decoration(s.getAsString()));
               }
            } else {
               steps.addAll(List.of(GenerationStep.Decoration.values()));
            }

            BiomeModifications.create(fabricId).add(ModificationPhase.REMOVALS, biomes, (sel, ctx) -> {
               for (ResourceLocation f : features) {
                  for (GenerationStep.Decoration step : steps) {
                     ctx.getGenerationSettings().removeFeature(step, ResourceKey.create(Registries.PLACED_FEATURE, f));
                  }
               }
            });
            return true;
         }
         case "neoforge:add_spawns" -> {
            Predicate<BiomeSelectionContext> biomes = biomes(json.get("biomes"));
            JsonElement raw = json.get("spawners");
            List<JsonObject> spawners = new ArrayList<>();
            if (raw.isJsonArray()) {
               raw.getAsJsonArray().forEach(e -> spawners.add(e.getAsJsonObject()));
            } else {
               spawners.add(raw.getAsJsonObject());
            }

            BiomeModifications.create(fabricId).add(ModificationPhase.ADDITIONS, biomes, (sel, ctx) -> {
               for (JsonObject s : spawners) {
                  EntityType<?> entity = BuiltInRegistries.ENTITY_TYPE.getValue(ResourceLocation.parse(s.get("type").getAsString()));
                  ctx.getSpawnSettings()
                     .addSpawn(
                        entity.getCategory(),
                        new MobSpawnSettings.SpawnerData(entity, s.get("weight").getAsInt(), s.get("minCount").getAsInt(), s.get("maxCount").getAsInt())
                     );
               }
            });
            return true;
         }
         case "neoforge:remove_spawns" -> {
            Predicate<BiomeSelectionContext> biomes = biomes(json.get("biomes"));
            JsonElement types = json.get("entity_types");
            BiomeModifications.create(fabricId).add(ModificationPhase.REMOVALS, biomes, (sel, ctx) -> ctx.getSpawnSettings().removeSpawns((cat, data) -> {
               ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(data.type);
               return matches(types, entityId, tag -> data.type.builtInRegistryHolder().is(TagKey.create(Registries.ENTITY_TYPE, tag)));
            }));
            return true;
         }
         case "neoforge:none" -> {
            return false;
         }
         default -> {
            WorldModifiers.BIOMES.put(id, json);
            return false;
         }
      }
   }

   private static GenerationStep.Decoration decoration(String name) {
      return GenerationStep.Decoration.valueOf(name.toUpperCase(java.util.Locale.ROOT));
   }

   private static List<ResourceLocation> ids(JsonElement element) {
      List<ResourceLocation> out = new ArrayList<>();
      if (element.isJsonArray()) {
         element.getAsJsonArray().forEach(e -> out.add(ResourceLocation.parse(e.getAsString())));
      } else if (element.isJsonPrimitive()) {
         out.add(ResourceLocation.parse(element.getAsString()));
      }

      return out;
   }

   private static Predicate<BiomeSelectionContext> biomes(JsonElement element) {
      return ctx -> matches(element, ctx.getBiomeKey().location(), tag -> ctx.hasTag(TagKey.create(Registries.BIOME, tag)));
   }

   private static boolean matches(JsonElement element, ResourceLocation id, Predicate<ResourceLocation> inTag) {
      if (element == null) {
         return false;
      }

      if (element.isJsonPrimitive()) {
         String s = element.getAsString();
         return s.startsWith("#") ? inTag.test(ResourceLocation.parse(s.substring(1))) : ResourceLocation.parse(s).equals(id);
      }

      if (element.isJsonArray()) {
         JsonArray arr = element.getAsJsonArray();
         for (JsonElement e : arr) {
            if (matches(e, id, inTag)) {
               return true;
            }
         }

         return false;
      }

      JsonObject obj = element.getAsJsonObject();
      String type = obj.has("type") ? obj.get("type").getAsString() : "";
      return switch (type) {
         case "neoforge:any" -> true;
         case "neoforge:or" -> matches(obj.get("values"), id, inTag);
         case "neoforge:and" -> {
            for (JsonElement e : obj.getAsJsonArray("values")) {
               if (!matches(e, id, inTag)) {
                  yield false;
               }
            }

            yield true;
         }
         case "neoforge:not" -> !matches(obj.get("value"), id, inTag);
         default -> false;
      };
   }
}
