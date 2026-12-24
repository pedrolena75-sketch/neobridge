package net.neoforged.neoforge.common.world;

public class ModifiableStructureInfo {
   private net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo originalStructureInfo;
   private net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo modifiedStructureInfo;
   public ModifiableStructureInfo(net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo p0) {
      this.originalStructureInfo = p0;
   }
   public net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo get() {
      return null;
   }
   public net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo getOriginalStructureInfo() {
      return this.originalStructureInfo;
   }
   public net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo getModifiedStructureInfo() {
      return this.modifiedStructureInfo;
   }
   public void applyStructureModifiers(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure> p0, java.util.List<net.neoforged.neoforge.common.world.StructureModifier> p1) {
   }

   public final static class StructureInfo {
      private net.minecraft.world.level.levelgen.structure.Structure.StructureSettings structureSettings;
      public StructureInfo(net.minecraft.world.level.levelgen.structure.Structure.StructureSettings p0) {
         this.structureSettings = p0;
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
      public net.minecraft.world.level.levelgen.structure.Structure.StructureSettings structureSettings() {
         return null;
      }

      public static class Builder {
         private net.neoforged.neoforge.common.world.StructureSettingsBuilder structureSettings;
         private Builder(net.neoforged.neoforge.common.world.StructureSettingsBuilder p0) {
         }
         public static net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder copyOf(net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo p0) {
            return null;
         }
         public net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo build() {
            return null;
         }
         public net.neoforged.neoforge.common.world.StructureSettingsBuilder getStructureSettings() {
            return this.structureSettings;
         }
      }
   }
}
