package net.neoforged.neoforge.client.model;

public final class ExtraFaceData {
   private int color;
   private int blockLight;
   private int skyLight;
   private boolean ambientOcclusion;
   public static final net.neoforged.neoforge.client.model.ExtraFaceData DEFAULT = null;
   public static final com.mojang.serialization.Codec<java.lang.Integer> COLOR = null;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.client.model.ExtraFaceData> CODEC = null;
   public ExtraFaceData(int p0, int p1, int p2, boolean p3) {
      this.color = p0;
      this.blockLight = p1;
      this.skyLight = p2;
      this.ambientOcclusion = p3;
   }
   public static net.neoforged.neoforge.client.model.ExtraFaceData read(com.google.gson.JsonElement p0, net.neoforged.neoforge.client.model.ExtraFaceData p1) {
      return (net.neoforged.neoforge.client.model.ExtraFaceData)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.ExtraFaceData.class, null, ExtraFaceData.class, "net/neoforged/neoforge/client/model/ExtraFaceData", "read");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ExtraFaceData.class, "net/neoforged/neoforge/client/model/ExtraFaceData", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public int color() {
      return 0;
   }
   public int blockLight() {
      return 0;
   }
   public int skyLight() {
      return 0;
   }
   public boolean ambientOcclusion() {
      return false;
   }
}
