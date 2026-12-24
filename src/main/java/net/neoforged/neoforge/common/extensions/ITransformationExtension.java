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
      return (net.minecraft.core.Direction)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Direction.class, this, ITransformationExtension.class, "net/neoforged/neoforge/common/extensions/ITransformationExtension", "rotateTransform");
   }
   public default com.mojang.math.Transformation blockCenterToCorner() {
      return (com.mojang.math.Transformation)dev.neobridge.runtime.LateLink.stub(com.mojang.math.Transformation.class, this, ITransformationExtension.class, "net/neoforged/neoforge/common/extensions/ITransformationExtension", "blockCenterToCorner");
   }
   public default com.mojang.math.Transformation blockCornerToCenter() {
      return (com.mojang.math.Transformation)dev.neobridge.runtime.LateLink.stub(com.mojang.math.Transformation.class, this, ITransformationExtension.class, "net/neoforged/neoforge/common/extensions/ITransformationExtension", "blockCornerToCenter");
   }
   public default com.mojang.math.Transformation applyOrigin(org.joml.Vector3f p0) {
      return (com.mojang.math.Transformation)dev.neobridge.runtime.LateLink.stub(com.mojang.math.Transformation.class, this, ITransformationExtension.class, "net/neoforged/neoforge/common/extensions/ITransformationExtension", "applyOrigin");
   }
}
