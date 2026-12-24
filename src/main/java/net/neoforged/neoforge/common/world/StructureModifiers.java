package net.neoforged.neoforge.common.world;

public final class StructureModifiers {
   private StructureModifiers() {
   }

   public final static class AddSpawnsStructureModifier implements net.neoforged.neoforge.common.world.StructureModifier {
      private net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures;
      private java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> spawners;
      public AddSpawnsStructureModifier(net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> p0, java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> p1) {
         this.structures = p0;
         this.spawners = p1;
      }
      public static net.neoforged.neoforge.common.world.StructureModifiers.AddSpawnsStructureModifier singleSpawn(net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> p0, net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData p1) {
         return null;
      }
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure> p0, net.neoforged.neoforge.common.world.StructureModifier.Phase p1, net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder p2) {
      }
      public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier> codec() {
         return null;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures() {
         return null;
      }
      public java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> spawners() {
         return null;
      }
   }

   public final static class ClearSpawnsStructureModifier implements net.neoforged.neoforge.common.world.StructureModifier {
      private net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures;
      private java.util.Set<net.minecraft.world.entity.MobCategory> categories;
      public ClearSpawnsStructureModifier(net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> p0, java.util.Set<net.minecraft.world.entity.MobCategory> p1) {
         this.structures = p0;
         this.categories = p1;
      }
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure> p0, net.neoforged.neoforge.common.world.StructureModifier.Phase p1, net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder p2) {
      }
      public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier> codec() {
         return null;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures() {
         return null;
      }
      public java.util.Set<net.minecraft.world.entity.MobCategory> categories() {
         return null;
      }
   }

   public final static class RemoveSpawnsStructureModifier implements net.neoforged.neoforge.common.world.StructureModifier {
      private net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures;
      private net.minecraft.core.HolderSet<net.minecraft.world.entity.EntityType<?>> entityTypes;
      public RemoveSpawnsStructureModifier(net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> p0, net.minecraft.core.HolderSet<net.minecraft.world.entity.EntityType<?>> p1) {
         this.structures = p0;
         this.entityTypes = p1;
      }
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure> p0, net.neoforged.neoforge.common.world.StructureModifier.Phase p1, net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder p2) {
      }
      public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier> codec() {
         return null;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures() {
         return null;
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.entity.EntityType<?>> entityTypes() {
         return null;
      }
   }
}
