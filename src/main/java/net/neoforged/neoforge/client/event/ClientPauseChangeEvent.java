package net.neoforged.neoforge.client.event;

public abstract class ClientPauseChangeEvent extends net.neoforged.bus.api.Event {
   private boolean pause;
   public ClientPauseChangeEvent(boolean p0) {
      this.pause = p0;
   }
   public boolean isPaused() {
      return false;
   }

   public static class Post extends net.neoforged.neoforge.client.event.ClientPauseChangeEvent {
      public Post(boolean p0) {
         super(false);
      }
   }

   public static class Pre extends net.neoforged.neoforge.client.event.ClientPauseChangeEvent implements net.neoforged.bus.api.ICancellableEvent {
      public Pre(boolean p0) {
         super(false);
      }
   }
}
