package net.neoforged.neoforge.common.util;

public final class TransformationHelper {
   private static final double THRESHOLD = 0.0D;
   public TransformationHelper() {
   }
   public static org.joml.Quaternionf quatFromXYZ(org.joml.Vector3f p0, boolean p1) {
      return null;
   }
   public static org.joml.Quaternionf quatFromXYZ(float[] p0, boolean p1) {
      return null;
   }
   public static org.joml.Quaternionf quatFromXYZ(float p0, float p1, float p2, boolean p3) {
      return null;
   }
   public static org.joml.Quaternionf makeQuaternion(float[] p0) {
      return null;
   }
   public static org.joml.Vector3f lerp(org.joml.Vector3f p0, org.joml.Vector3f p1, float p2) {
      return null;
   }
   public static org.joml.Quaternionf slerp(org.joml.Quaternionfc p0, org.joml.Quaternionfc p1, float p2) {
      return null;
   }
   public static com.mojang.math.Transformation slerp(com.mojang.math.Transformation p0, com.mojang.math.Transformation p1, float p2) {
      return null;
   }
   public static boolean epsilonEquals(org.joml.Vector4f p0, org.joml.Vector4f p1, float p2) {
      return false;
   }

   public static class Deserializer implements com.google.gson.JsonDeserializer<com.mojang.math.Transformation> {
      public Deserializer() {
      }
      public com.mojang.math.Transformation deserialize(com.google.gson.JsonElement p0, java.lang.reflect.Type p1, com.google.gson.JsonDeserializationContext p2) {
         return null;
      }
      private static org.joml.Vector3f parseOrigin(com.google.gson.JsonObject p0) {
         return null;
      }
      public static org.joml.Matrix4f parseMatrix(com.google.gson.JsonElement p0) {
         return null;
      }
      public static float[] parseFloatArray(com.google.gson.JsonElement p0, int p1, java.lang.String p2) {
         return null;
      }
      public static org.joml.Quaternionf parseAxisRotation(com.google.gson.JsonElement p0) {
         return null;
      }
      public static org.joml.Quaternionf parseRotation(com.google.gson.JsonElement p0) {
         return null;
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
         return null;
      }
      public java.lang.String getSerializedName() {
         return null;
      }
      public static net.neoforged.neoforge.common.util.TransformationHelper.TransformOrigin fromString(java.lang.String p0) {
         return null;
      }
   }
}
