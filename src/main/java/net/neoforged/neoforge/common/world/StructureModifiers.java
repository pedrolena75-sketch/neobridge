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
         return (net.neoforged.neoforge.common.world.StructureModifiers.AddSpawnsStructureModifier)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.StructureModifiers.AddSpawnsStructureModifier.class, null, StructureModifiers.AddSpawnsStructureModifier.class, "net/neoforged/neoforge/common/world/StructureModifiers$AddSpawnsStructureModifier", "singleSpawn");
      }
      public void modify(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure> p0, net.neoforged.neoforge.common.world.StructureModifier.Phase p1, net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder p2) {
      }
      public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier> codec() {
         return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, StructureModifiers.AddSpawnsStructureModifier.class, "net/neoforged/neoforge/common/world/StructureModifiers$AddSpawnsStructureModifier", "codec");
      }
      public final java.lang.String toString() {
         return "AddSpawnsStructureModifier[structures=" + this.structures + ", spawners=" + this.spawners + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.structures, this.spawners);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof AddSpawnsStructureModifier other && java.util.Objects.equals(this.structures, other.structures) && java.util.Objects.equals(this.spawners, other.spawners);
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures() {
         return this.structures;
      }
      public java.util.List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> spawners() {
         return this.spawners;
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
         return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, StructureModifiers.ClearSpawnsStructureModifier.class, "net/neoforged/neoforge/common/world/StructureModifiers$ClearSpawnsStructureModifier", "codec");
      }
      public final java.lang.String toString() {
         return "ClearSpawnsStructureModifier[structures=" + this.structures + ", categories=" + this.categories + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.structures, this.categories);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof ClearSpawnsStructureModifier other && java.util.Objects.equals(this.structures, other.structures) && java.util.Objects.equals(this.categories, other.categories);
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures() {
         return this.structures;
      }
      public java.util.Set<net.minecraft.world.entity.MobCategory> categories() {
         return this.categories;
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
         return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, StructureModifiers.RemoveSpawnsStructureModifier.class, "net/neoforged/neoforge/common/world/StructureModifiers$RemoveSpawnsStructureModifier", "codec");
      }
      public final java.lang.String toString() {
         return "RemoveSpawnsStructureModifier[structures=" + this.structures + ", entityTypes=" + this.entityTypes + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.structures, this.entityTypes);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof RemoveSpawnsStructureModifier other && java.util.Objects.equals(this.structures, other.structures) && java.util.Objects.equals(this.entityTypes, other.entityTypes);
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.level.levelgen.structure.Structure> structures() {
         return this.structures;
      }
      public net.minecraft.core.HolderSet<net.minecraft.world.entity.EntityType<?>> entityTypes() {
         return this.entityTypes;
      }
   }
}
