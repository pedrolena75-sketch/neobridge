package net.neoforged.neoforge.client.event;

public class ScreenshotEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   public static final net.minecraft.network.chat.Component DEFAULT_CANCEL_REASON = null;
   private com.mojang.blaze3d.platform.NativeImage image;
   private java.io.File screenshotFile;
   private net.minecraft.network.chat.Component resultMessage;
   public ScreenshotEvent(com.mojang.blaze3d.platform.NativeImage p0, java.io.File p1) {
      this.image = p0;
   }
   public com.mojang.blaze3d.platform.NativeImage getImage() {
      return this.image;
   }
   public java.io.File getScreenshotFile() {
      return this.screenshotFile;
   }
   public void setScreenshotFile(java.io.File p0) {
      this.screenshotFile = p0;
   }
   public net.minecraft.network.chat.Component getResultMessage() {
      return this.resultMessage;
   }
   public void setResultMessage(net.minecraft.network.chat.Component p0) {
      this.resultMessage = p0;
   }
   public net.minecraft.network.chat.Component getCancelMessage() {
      return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, this, ScreenshotEvent.class, "net/neoforged/neoforge/client/event/ScreenshotEvent", "getCancelMessage");
   }
}
