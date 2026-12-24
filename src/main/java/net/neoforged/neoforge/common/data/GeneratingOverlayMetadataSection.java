package net.neoforged.neoforge.common.data;

public final class GeneratingOverlayMetadataSection {
   private java.util.List<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.server.packs.OverlayMetadataSection.OverlayEntry>> overlays;
   private static final com.mojang.serialization.Codec<net.neoforged.neoforge.common.data.GeneratingOverlayMetadataSection> CODEC = null;
   public static final net.minecraft.server.packs.metadata.MetadataSectionType<net.neoforged.neoforge.common.data.GeneratingOverlayMetadataSection> TYPE = null;
   public static final net.minecraft.server.packs.metadata.MetadataSectionType<net.neoforged.neoforge.common.data.GeneratingOverlayMetadataSection> NEOFORGE_TYPE = null;
   public GeneratingOverlayMetadataSection(java.util.List<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.server.packs.OverlayMetadataSection.OverlayEntry>> p0) {
      this.overlays = p0;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, GeneratingOverlayMetadataSection.class, "net/neoforged/neoforge/common/data/GeneratingOverlayMetadataSection", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.List<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.server.packs.OverlayMetadataSection.OverlayEntry>> overlays() {
      return (java.util.List<net.neoforged.neoforge.common.conditions.WithConditions<net.minecraft.server.packs.OverlayMetadataSection.OverlayEntry>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, GeneratingOverlayMetadataSection.class, "net/neoforged/neoforge/common/data/GeneratingOverlayMetadataSection", "overlays");
   }
}
