package net.neoforged.neoforge.event.entity.player;

public class ClientInformationUpdatedEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.server.level.ClientInformation oldInformation;
   private net.minecraft.server.level.ClientInformation updatedInformation;
   public ClientInformationUpdatedEvent(net.minecraft.server.level.ServerPlayer p0, net.minecraft.server.level.ClientInformation p1, net.minecraft.server.level.ClientInformation p2) {
      super((net.minecraft.world.entity.player.Player)null);
      this.oldInformation = p1;
      this.updatedInformation = p2;
   }
   public net.minecraft.server.level.ServerPlayer getEntity() {
      return (net.minecraft.server.level.ServerPlayer)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.level.ServerPlayer.class, this, ClientInformationUpdatedEvent.class, "net/neoforged/neoforge/event/entity/player/ClientInformationUpdatedEvent", "getEntity");
   }
   public net.minecraft.server.level.ClientInformation getUpdatedInformation() {
      return this.updatedInformation;
   }
   public net.minecraft.server.level.ClientInformation getOldInformation() {
      return this.oldInformation;
   }
}
