package net.neoforged.neoforge.common.util;

public final class TransformationHelper {
   private static final double THRESHOLD = 0.0D;
   public TransformationHelper() {
   }
   public static org.joml.Quaternionf quatFromXYZ(org.joml.Vector3f p0, boolean p1) {
      return (org.joml.Quaternionf)dev.neobridge.runtime.LateLink.stub(org.joml.Quaternionf.class, null, TransformationHelper.class, "net/neoforged/neoforge/common/util/TransformationHelper", "quatFromXYZ");
   }
   public static org.joml.Quaternionf quatFromXYZ(float[] p0, boolean p1) {
      return (org.joml.Quaternionf)dev.neobridge.runtime.LateLink.stub(org.joml.Quaternionf.class, null, TransformationHelper.class, "net/neoforged/neoforge/common/util/TransformationHelper", "quatFromXYZ");
   }
   public static org.joml.Quaternionf quatFromXYZ(float p0, float p1, float p2, boolean p3) {
      return (org.joml.Quaternionf)dev.neobridge.runtime.LateLink.stub(org.joml.Quaternionf.class, null, TransformationHelper.class, "net/neoforged/neoforge/common/util/TransformationHelper", "quatFromXYZ");
   }
   public static org.joml.Quaternionf makeQuaternion(float[] p0) {
      return (org.joml.Quaternionf)dev.neobridge.runtime.LateLink.stub(org.joml.Quaternionf.class, null, TransformationHelper.class, "net/neoforged/neoforge/common/util/TransformationHelper", "makeQuaternion");
   }
   public static org.joml.Vector3f lerp(org.joml.Vector3f p0, org.joml.Vector3f p1, float p2) {
      return (org.joml.Vector3f)dev.neobridge.runtime.LateLink.stub(org.joml.Vector3f.class, null, TransformationHelper.class, "net/neoforged/neoforge/common/util/TransformationHelper", "lerp");
   }
   public static org.joml.Quaternionf slerp(org.joml.Quaternionfc p0, org.joml.Quaternionfc p1, float p2) {
      return (org.joml.Quaternionf)dev.neobridge.runtime.LateLink.stub(org.joml.Quaternionf.class, null, TransformationHelper.class, "net/neoforged/neoforge/common/util/TransformationHelper", "slerp");
   }
   public static com.mojang.math.Transformation slerp(com.mojang.math.Transformation p0, com.mojang.math.Transformation p1, float p2) {
      return (com.mojang.math.Transformation)dev.neobridge.runtime.LateLink.stub(com.mojang.math.Transformation.class, null, TransformationHelper.class, "net/neoforged/neoforge/common/util/TransformationHelper", "slerp");
   }
   public static boolean epsilonEquals(org.joml.Vector4f p0, org.joml.Vector4f p1, float p2) {
      return false;
   }

   public static class Deserializer implements com.google.gson.JsonDeserializer<com.mojang.math.Transformation> {
      public Deserializer() {
      }
      public com.mojang.math.Transformation deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) {
         return (com.mojang.math.Transformation)dev.neobridge.runtime.LateLink.stub(com.mojang.math.Transformation.class, this, TransformationHelper.Deserializer.class, "net/neoforged/neoforge/common/util/TransformationHelper$Deserializer", "deserialize");
      }
      private static org.joml.Vector3f parseOrigin(com.google.gson.JsonObject p0) {
         return (org.joml.Vector3f)dev.neobridge.runtime.LateLink.stub(org.joml.Vector3f.class, null, TransformationHelper.Deserializer.class, "net/neoforged/neoforge/common/util/TransformationHelper$Deserializer", "parseOrigin");
      }
      public static org.joml.Matrix4f parseMatrix(com.google.gson.JsonElement p0) {
         return (org.joml.Matrix4f)dev.neobridge.runtime.LateLink.stub(org.joml.Matrix4f.class, null, TransformationHelper.Deserializer.class, "net/neoforged/neoforge/common/util/TransformationHelper$Deserializer", "parseMatrix");
      }
      public static float[] parseFloatArray(com.google.gson.JsonElement p0, int p1, java.lang.String p2) {
         return (float[])dev.neobridge.runtime.LateLink.stub(float[].class, null, TransformationHelper.Deserializer.class, "net/neoforged/neoforge/common/util/TransformationHelper$Deserializer", "parseFloatArray");
      }
      public static org.joml.Quaternionf parseAxisRotation(com.google.gson.JsonElement p0) {
         return (org.joml.Quaternionf)dev.neobridge.runtime.LateLink.stub(org.joml.Quaternionf.class, null, TransformationHelper.Deserializer.class, "net/neoforged/neoforge/common/util/TransformationHelper$Deserializer", "parseAxisRotation");
      }
      public static org.joml.Quaternionf parseRotation(com.google.gson.JsonElement p0) {
         return (org.joml.Quaternionf)dev.neobridge.runtime.LateLink.stub(org.joml.Quaternionf.class, null, TransformationHelper.Deserializer.class, "net/neoforged/neoforge/common/util/TransformationHelper$Deserializer", "parseRotation");
      }
   }

   public enum TransformOrigin implements net.minecraft.util.StringRepresentable {
      CENTER((org.joml.Vector3f)null, (java.lang.String)null), CORNER((org.joml.Vector3f)null, (java.lang.String)null), OPPOSING_CORNER((org.joml.Vector3f)null, (java.lang.String)null);
      private org.joml.Vector3f vec;
      private java.lang.String name;
      private TransformOrigin(org.joml.Vector3f p0, java.lang.String p1) {
         this.vec = p0;
         this.name = p1;
      }
      public org.joml.Vector3f getVector() {
         return (org.joml.Vector3f)dev.neobridge.runtime.LateLink.stub(org.joml.Vector3f.class, this, TransformationHelper.TransformOrigin.class, "net/neoforged/neoforge/common/util/TransformationHelper$TransformOrigin", "getVector");
      }
      public java.lang.String getSerializedName() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, TransformationHelper.TransformOrigin.class, "net/neoforged/neoforge/common/util/TransformationHelper$TransformOrigin", "getSerializedName");
      }
      public static net.neoforged.neoforge.common.util.TransformationHelper.TransformOrigin fromString(java.lang.String p0) {
         return (net.neoforged.neoforge.common.util.TransformationHelper.TransformOrigin)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.util.TransformationHelper.TransformOrigin.class, null, TransformationHelper.TransformOrigin.class, "net/neoforged/neoforge/common/util/TransformationHelper$TransformOrigin", "fromString");
      }
   }
}
