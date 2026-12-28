package net.neoforged.neoforge.client.event;

public class ClientChatEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private java.lang.String message;
   private java.lang.String originalMessage;
   public ClientChatEvent(java.lang.String p0) {
      this.originalMessage = p0;
      this.message = p0;
   }
   public java.lang.String getMessage() {
      return this.message;
   }
   public void setMessage(java.lang.String p0) {
      this.message = p0;
   }
   public java.lang.String getOriginalMessage() {
      return this.originalMessage;
   }
}
