package net.neoforged.neoforge.client.extensions;

public interface IDimensionSpecialEffectsExtension {
   public default boolean renderClouds(net.minecraft.client.multiplayer.ClientLevel p0, int p1, float p2, com.mojang.blaze3d.vertex.PoseStack p3, double p4, double p5, double p6, org.joml.Matrix4f p7, org.joml.Matrix4f p8) {
      return false;
   }
   public default boolean renderSky(net.minecraft.client.multiplayer.ClientLevel p0, int p1, float p2, org.joml.Matrix4f p3, net.minecraft.client.Camera p4, org.joml.Matrix4f p5, boolean p6, java.lang.Runnable p7) {
      return false;
   }
   public default boolean renderSnowAndRain(net.minecraft.client.multiplayer.ClientLevel p0, int p1, float p2, net.minecraft.client.renderer.LightTexture p3, double p4, double p5, double p6) {
      return false;
   }
   public default boolean tickRain(net.minecraft.client.multiplayer.ClientLevel p0, int p1, net.minecraft.client.Camera p2) {
      return false;
   }
   public default void adjustLightmapColors(net.minecraft.client.multiplayer.ClientLevel p0, float p1, float p2, float p3, float p4, int p5, int p6, org.joml.Vector3f p7) {
   }
}
