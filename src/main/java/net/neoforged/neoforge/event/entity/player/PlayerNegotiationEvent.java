package net.neoforged.neoforge.event.entity.player;

public class PlayerNegotiationEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.network.Connection connection;
   private com.mojang.authlib.GameProfile profile;
   private java.util.List<java.util.concurrent.Future<java.lang.Void>> futures;
   public PlayerNegotiationEvent(net.minecraft.network.Connection p0, com.mojang.authlib.GameProfile p1, java.util.List<java.util.concurrent.Future<java.lang.Void>> p2) {
      this.connection = p0;
      this.profile = p1;
      this.futures = p2;
   }
   public void enqueueWork(java.lang.Runnable p0) {
      this.enqueueWork(java.util.concurrent.CompletableFuture.runAsync(p0));
   }
   public void enqueueWork(java.util.concurrent.Future<java.lang.Void> p0) {
      this.futures.add(p0);
   }
   public net.minecraft.network.Connection getConnection() {
      return this.connection;
   }
   public com.mojang.authlib.GameProfile getProfile() {
      return this.profile;
   }
}
