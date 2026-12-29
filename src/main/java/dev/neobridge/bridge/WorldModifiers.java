package dev.neobridge.bridge;

import com.google.common.base.Suppliers;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.neobridge.NeoBridge;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo;
import net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo;
import net.neoforged.neoforge.common.world.StructureModifier;

/**
 * Os modificadores de bioma que a API de biomas do Fabric nao sabe exprimir (os tipos proprios dos mods, grutas, custos
 * de spawn) e todos os de estrutura. Correm como no NeoForge: cada um mexe num construtor com os dados do bioma, e o
 * resultado fica no proprio bioma, que aqui nao tem o "modifiableBiomeInfo" a parte.
 */
public final class WorldModifiers {
   static final Map<ResourceLocation, JsonObject> BIOMES = new LinkedHashMap<>();
   static final Map<ResourceLocation, JsonObject> STRUCTURES = new LinkedHashMap<>();

   private WorldModifiers() {
   }

   /** Quando o servidor acaba de se construir: os registos do mundo ja estao completos e ainda nao ha nenhum nivel. */
   public static void apply(RegistryAccess registries) {
      List<BiomeModifier> biomeModifiers = parse(BIOMES, BiomeModifier.DIRECT_CODEC, registries);
      List<StructureModifier> structureModifiers = parse(STRUCTURES, StructureModifier.DIRECT_CODEC, registries);
      if (!biomeModifiers.isEmpty()) {
         Registry<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);
         biomes.listElements().forEach(holder -> modify(holder, biomes, biomeModifiers));
         registries.lookupOrThrow(Registries.LEVEL_STEM).forEach(stem -> {
            var generator = stem.generator();
            generator.featuresPerStep = Suppliers.memoize(
               () -> FeatureSorter.buildFeaturesPerStep(
                  List.copyOf(generator.getBiomeSource().possibleBiomes()), biome -> generator.getBiomeGenerationSettings(biome).features(), true
               )
            );
         });
      }

      if (!structureModifiers.isEmpty()) {
         registries.lookupOrThrow(Registries.STRUCTURE).listElements().forEach(holder -> {
            Structure structure = holder.value();
            StructureInfo.Builder builder = StructureInfo.Builder.copyOf(new StructureInfo(structure.settings));
            for (StructureModifier.Phase phase : StructureModifier.Phase.values()) {
               structureModifiers.forEach(modifier -> modifier.modify(holder, phase, builder));
            }

            structure.settings = builder.build().structureSettings();
         });
      }

      if (biomeModifiers.size() + structureModifiers.size() > 0) {
         NeoBridge.LOG.info("{} modificador(es) de bioma e {} de estrutura do NeoForge aplicados", biomeModifiers.size(), structureModifiers.size());
      }
   }

   private static void modify(Holder.Reference<Biome> holder, Registry<Biome> registry, List<BiomeModifier> modifiers) {
      Biome biome = holder.value();
      BiomeInfo original = new BiomeInfo(biome.climateSettings, biome.specialEffects, biome.generationSettings, biome.mobSettings);
      BiomeInfo.Builder builder = BiomeInfo.Builder.copyOf(original);
      for (BiomeModifier.Phase phase : BiomeModifier.Phase.values()) {
         modifiers.forEach(modifier -> modifier.modify(holder, phase, builder));
      }

      BiomeInfo modified = builder.build();
      JsonElement before = Biome.NETWORK_CODEC.encodeStart(JsonOps.INSTANCE, biome).result().orElse(null);
      biome.climateSettings = modified.climateSettings();
      biome.specialEffects = modified.effects();
      biome.generationSettings = modified.generationSettings();
      biome.mobSettings = modified.mobSpawnSettings();
      if (before == null || !before.equals(Biome.NETWORK_CODEC.encodeStart(JsonOps.INSTANCE, biome).result().orElse(null))) {
         // o cliente usaria o bioma do pacote que ja conhece: sem essa marca o servidor manda-lhe o modificado
         registry.registrationInfo(holder.key())
            .ifPresent(info -> ((MappedRegistry<Biome>)registry).registrationInfos.put(holder.key(), new RegistrationInfo(Optional.empty(), info.lifecycle())));
      }
   }

   private static <T> List<T> parse(Map<ResourceLocation, JsonObject> jsons, Codec<T> codec, RegistryAccess registries) {
      List<T> out = new ArrayList<>();
      RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
      jsons.forEach((id, json) -> codec.parse(ops, json)
         .resultOrPartial(error -> NeoBridge.LOG.warn("Modificador de mundo {} ignorado: {}", id, error))
         .ifPresent(out::add));
      return out;
   }
}
