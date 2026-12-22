package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class ViewportEvent extends Event {
   private final GameRenderer renderer;
   private final Camera camera;
   private final double partialTick;

   protected ViewportEvent(GameRenderer renderer, Camera camera, double partialTick) {
      this.renderer = renderer;
      this.camera = camera;
      this.partialTick = partialTick;
   }

   public GameRenderer getRenderer() {
      return this.renderer;
   }

   public Camera getCamera() {
      return this.camera;
   }

   public double getPartialTick() {
      return this.partialTick;
   }

   public static class RenderFog extends ViewportEvent implements ICancellableEvent {
      private final FogRenderer.FogMode mode;
      private final com.mojang.blaze3d.shaders.FogShape originalShape;
      private float farPlaneDistance;
      private float nearPlaneDistance;
      private FogShape fogShape;

      public RenderFog(FogRenderer.FogMode mode, Camera camera, float partialTicks, float nearPlaneDistance, float farPlaneDistance, FogShape fogShape) {
         super(null, camera, partialTicks);
         this.mode = mode;
         this.nearPlaneDistance = nearPlaneDistance;
         this.farPlaneDistance = farPlaneDistance;
         this.fogShape = fogShape;
         this.originalShape = fogShape;
      }

      public FogRenderer.FogMode getMode() {
         return this.mode;
      }

      public net.minecraft.world.level.material.FogType getType() {
         return this.getCamera().getFluidInCamera();
      }

      public float getFarPlaneDistance() {
         return this.farPlaneDistance;
      }

      public float getNearPlaneDistance() {
         return this.nearPlaneDistance;
      }

      public FogShape getFogShape() {
         return this.fogShape;
      }

      public void setFarPlaneDistance(float distance) {
         this.farPlaneDistance = distance;
      }

      public void setNearPlaneDistance(float distance) {
         this.nearPlaneDistance = distance;
      }

      public void setFogShape(FogShape shape) {
         this.fogShape = shape;
      }

      public void scaleFarPlaneDistance(float factor) {
         this.farPlaneDistance *= factor;
      }

      public void scaleNearPlaneDistance(float factor) {
         this.nearPlaneDistance *= factor;
      }
   }

   public static class ComputeFogColor extends ViewportEvent {
      private float red;
      private float green;
      private float blue;

      public ComputeFogColor(Camera camera, float partialTicks, float red, float green, float blue) {
         super(null, camera, partialTicks);
         this.red = red;
         this.green = green;
         this.blue = blue;
      }

      public float getRed() {
         return this.red;
      }

      public void setRed(float red) {
         this.red = red;
      }

      public float getGreen() {
         return this.green;
      }

      public void setGreen(float green) {
         this.green = green;
      }

      public float getBlue() {
         return this.blue;
      }

      public void setBlue(float blue) {
         this.blue = blue;
      }
   }

   public static class ComputeCameraAngles extends ViewportEvent {
      private float yaw;
      private float pitch;
      private float roll;

      public ComputeCameraAngles(GameRenderer renderer, Camera camera, double renderPartialTicks, float yaw, float pitch, float roll) {
         super(renderer, camera, renderPartialTicks);
         this.yaw = yaw;
         this.pitch = pitch;
         this.roll = roll;
      }

      public float getYaw() {
         return this.yaw;
      }

      public void setYaw(float yaw) {
         this.yaw = yaw;
      }

      public float getPitch() {
         return this.pitch;
      }

      public void setPitch(float pitch) {
         this.pitch = pitch;
      }

      public float getRoll() {
         return this.roll;
      }

      public void setRoll(float roll) {
         this.roll = roll;
      }
   }

   public static class ComputeFov extends ViewportEvent {
      private final boolean usedConfiguredFov;
      private double fov;

      public ComputeFov(GameRenderer renderer, Camera camera, double renderPartialTicks, double fov, boolean usedConfiguredFov) {
         super(renderer, camera, renderPartialTicks);
         this.usedConfiguredFov = usedConfiguredFov;
         this.fov = fov;
      }

      public double getFOV() {
         return this.fov;
      }

      public void setFOV(double fov) {
         this.fov = fov;
      }

      public boolean usedConfiguredFov() {
         return this.usedConfiguredFov;
      }
   }
}
