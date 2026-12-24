package net.neoforged.neoforge.common.world;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class BiomeModifiers {
   private BiomeModifiers() {
   }

   public record AddFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, GenerationStep.Decoration step) implements BiomeModifier {
      @Override
      public MapCodec<? extends BiomeModifier> codec() {
         return MapCodec.unit(this);
      }
      
      // Gerado para o 1.21.4: o AddFeaturesBiomeModifier so declarava a forma publica e este
      // metodo abstrato do supertipo ficou por implementar.
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome, net.neoforged.neoforge.common.world.BiomeModifier.Phase phase, net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder builder) {
      }
   }

   public record RemoveFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, Set<GenerationStep.Decoration> steps)
      implements BiomeModifier {
      public static RemoveFeaturesBiomeModifier allSteps(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features) {
         return new RemoveFeaturesBiomeModifier(biomes, features, Set.of(GenerationStep.Decoration.values()));
      }

      @Override
      public MapCodec<? extends BiomeModifier> codec() {
         return MapCodec.unit(this);
      }
      
      // Gerado para o 1.21.4: o RemoveFeaturesBiomeModifier so declarava a forma publica e este
      // metodo abstrato do supertipo ficou por implementar.
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome, net.neoforged.neoforge.common.world.BiomeModifier.Phase phase, net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder builder) {
      }
   }

   public record AddSpawnsBiomeModifier(HolderSet<Biome> biomes, List<MobSpawnSettings.SpawnerData> spawners) implements BiomeModifier {
      public static AddSpawnsBiomeModifier singleSpawn(HolderSet<Biome> biomes, MobSpawnSettings.SpawnerData spawner) {
         return new AddSpawnsBiomeModifier(biomes, List.of(spawner));
      }

      @Override
      public MapCodec<? extends BiomeModifier> codec() {
         return MapCodec.unit(this);
      }
      
      // Gerado para o 1.21.4: o AddSpawnsBiomeModifier so declarava a forma publica e este
      // metodo abstrato do supertipo ficou por implementar.
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome, net.neoforged.neoforge.common.world.BiomeModifier.Phase phase, net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder builder) {
      }
   }

   public record RemoveSpawnsBiomeModifier(HolderSet<Biome> biomes, HolderSet<EntityType<?>> entityTypes) implements BiomeModifier {
      @Override
      public MapCodec<? extends BiomeModifier> codec() {
         return MapCodec.unit(this);
      }
      
      // Gerado para o 1.21.4: o RemoveSpawnsBiomeModifier so declarava a forma publica e este
      // metodo abstrato do supertipo ficou por implementar.
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome, net.neoforged.neoforge.common.world.BiomeModifier.Phase phase, net.neoforged.neoforge.common.world.ModifiableBiomeInfo.BiomeInfo.Builder builder) {
      }
   }
}
