package net.neoforged.neoforge.client.event;

public class CalculateDetachedCameraDistanceEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.client.Camera camera;
   private boolean cameraFlipped;
   private float entityScale;
   private float distance;
   public CalculateDetachedCameraDistanceEvent(net.minecraft.client.Camera p0, boolean p1, float p2, float p3) {
      this.camera = p0;
      this.cameraFlipped = p1;
      this.entityScale = p2;
   }
   public net.minecraft.client.Camera getCamera() {
      return this.camera;
   }
   public boolean isCameraFlipped() {
      return this.cameraFlipped;
   }
   public float getEntityScalingFactor() {
      return 0.0F;
   }
   public float getDistance() {
      return this.distance;
   }
   public void setDistance(float p0) {
      this.distance = p0;
   }
}
