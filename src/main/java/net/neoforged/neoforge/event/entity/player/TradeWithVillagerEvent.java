package net.neoforged.neoforge.event.entity.player;

public class TradeWithVillagerEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.world.item.trading.MerchantOffer offer;
   private net.minecraft.world.entity.npc.AbstractVillager abstractVillager;
   public TradeWithVillagerEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.trading.MerchantOffer p1, net.minecraft.world.entity.npc.AbstractVillager p2) {
      super((net.minecraft.world.entity.player.Player)null);
      this.offer = p1;
      this.abstractVillager = p2;
   }
   public net.minecraft.world.item.trading.MerchantOffer getMerchantOffer() {
      return (net.minecraft.world.item.trading.MerchantOffer)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.trading.MerchantOffer.class, this, TradeWithVillagerEvent.class, "net/neoforged/neoforge/event/entity/player/TradeWithVillagerEvent", "getMerchantOffer");
   }
   public net.minecraft.world.entity.npc.AbstractVillager getAbstractVillager() {
      return this.abstractVillager;
   }
}
