package net.neoforged.neoforge.common.extensions;

public interface ITransformationExtension {
   public default boolean isIdentity() {
      return false;
   }
   public default void transformPosition(org.joml.Vector4f p0) {
   }
   public default void transformNormal(org.joml.Vector3f p0) {
   }
   public default net.minecraft.core.Direction rotateTransform(net.minecraft.core.Direction p0) {
      return null;
   }
   public default com.mojang.math.Transformation blockCenterToCorner() {
      return null;
   }
   public default com.mojang.math.Transformation blockCornerToCenter() {
      return null;
   }
   public default com.mojang.math.Transformation applyOrigin(org.joml.Vector3f p0) {
      return null;
   }
}
