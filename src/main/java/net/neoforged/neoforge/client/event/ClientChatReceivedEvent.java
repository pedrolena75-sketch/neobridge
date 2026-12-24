package net.neoforged.neoforge.client.event;

public class ClientChatReceivedEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.network.chat.Component message;
   private net.minecraft.network.chat.ChatType.Bound boundChatType;
   private java.util.UUID sender;
   public ClientChatReceivedEvent(net.minecraft.network.chat.ChatType.Bound p0, net.minecraft.network.chat.Component p1, java.util.UUID p2) {
      this.boundChatType = p0;
      this.sender = p2;
   }
   public net.minecraft.network.chat.Component getMessage() {
      return this.message;
   }
   public void setMessage(net.minecraft.network.chat.Component p0) {
      this.message = p0;
   }
   public net.minecraft.network.chat.ChatType.Bound getBoundChatType() {
      return this.boundChatType;
   }
   public java.util.UUID getSender() {
      return this.sender;
   }
   public boolean isSystem() {
      return false;
   }

   public static class Player extends net.neoforged.neoforge.client.event.ClientChatReceivedEvent {
      private net.minecraft.network.chat.PlayerChatMessage playerChatMessage;
      public Player(net.minecraft.network.chat.ChatType.Bound p0, net.minecraft.network.chat.Component p1, net.minecraft.network.chat.PlayerChatMessage p2, java.util.UUID p3) {
         super((net.minecraft.network.chat.ChatType.Bound)null, (net.minecraft.network.chat.Component)null, (java.util.UUID)null);
         this.playerChatMessage = p2;
      }
      public net.minecraft.network.chat.PlayerChatMessage getPlayerChatMessage() {
         return this.playerChatMessage;
      }
   }

   public static class System extends net.neoforged.neoforge.client.event.ClientChatReceivedEvent {
      private boolean overlay;
      public System(net.minecraft.network.chat.Component p0, boolean p1) {
         super((net.minecraft.network.chat.ChatType.Bound)null, (net.minecraft.network.chat.Component)null, (java.util.UUID)null);
         this.overlay = p1;
      }
      public boolean isOverlay() {
         return this.overlay;
      }
   }
}
