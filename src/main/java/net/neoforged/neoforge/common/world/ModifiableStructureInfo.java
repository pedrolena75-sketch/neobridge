package net.neoforged.neoforge.common.world;

public class ModifiableStructureInfo {
   private net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo originalStructureInfo;
   private net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo modifiedStructureInfo;
   public ModifiableStructureInfo(net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo p0) {
      this.originalStructureInfo = p0;
   }
   public net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo get() {
      return (net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.class, this, ModifiableStructureInfo.class, "net/neoforged/neoforge/common/world/ModifiableStructureInfo", "get");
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
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModifiableStructureInfo.StructureInfo.class, "net/neoforged/neoforge/common/world/ModifiableStructureInfo$StructureInfo", "toString");
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.structureSettings);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof StructureInfo other && java.util.Objects.equals(this.structureSettings, other.structureSettings);
      }
      public net.minecraft.world.level.levelgen.structure.Structure.StructureSettings structureSettings() {
         return (net.minecraft.world.level.levelgen.structure.Structure.StructureSettings)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.levelgen.structure.Structure.StructureSettings.class, this, ModifiableStructureInfo.StructureInfo.class, "net/neoforged/neoforge/common/world/ModifiableStructureInfo$StructureInfo", "structureSettings");
      }

      public static class Builder {
         private net.neoforged.neoforge.common.world.StructureSettingsBuilder structureSettings;
         private Builder(net.neoforged.neoforge.common.world.StructureSettingsBuilder p0) {
         }
         public static net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder copyOf(net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo p0) {
            return (net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder.class, null, ModifiableStructureInfo.StructureInfo.Builder.class, "net/neoforged/neoforge/common/world/ModifiableStructureInfo$StructureInfo$Builder", "copyOf");
         }
         public net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo build() {
            return (net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.class, this, ModifiableStructureInfo.StructureInfo.Builder.class, "net/neoforged/neoforge/common/world/ModifiableStructureInfo$StructureInfo$Builder", "build");
         }
         public net.neoforged.neoforge.common.world.StructureSettingsBuilder getStructureSettings() {
            return this.structureSettings;
         }
      }
   }
}
