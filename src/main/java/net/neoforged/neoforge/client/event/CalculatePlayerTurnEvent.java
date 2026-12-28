package net.neoforged.neoforge.client.event;

public class CalculatePlayerTurnEvent extends net.neoforged.bus.api.Event {
   private double mouseSensitivity;
   private boolean cinematicCameraEnabled;
   public CalculatePlayerTurnEvent(double p0, boolean p1) {
      this.mouseSensitivity = p0;
      this.cinematicCameraEnabled = p1;
   }
   public double getMouseSensitivity() {
      return this.mouseSensitivity;
   }
   public void setMouseSensitivity(double p0) {
      this.mouseSensitivity = p0;
   }
   public boolean getCinematicCameraEnabled() {
      return this.cinematicCameraEnabled;
   }
   public void setCinematicCameraEnabled(boolean p0) {
      this.cinematicCameraEnabled = p0;
   }
}
