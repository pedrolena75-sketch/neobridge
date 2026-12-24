package net.neoforged.neoforge.common;

public class BasicItemListing implements net.minecraft.world.entity.npc.VillagerTrades.ItemListing {
   protected net.minecraft.world.item.ItemStack price;
   protected net.minecraft.world.item.ItemStack price2;
   protected net.minecraft.world.item.ItemStack forSale;
   protected int maxTrades;
   protected int xp;
   protected float priceMult;
   public BasicItemListing(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.item.ItemStack p2, int p3, int p4, float p5) {
      this.price = p0;
      this.price2 = p1;
      this.forSale = p2;
      this.maxTrades = p3;
      this.xp = p4;
      this.priceMult = p5;
   }
   public BasicItemListing(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, int p2, int p3, float p4) {
      this.price = p0;
      this.price2 = p1;
      this.forSale = null;
      this.maxTrades = p2;
      this.xp = p3;
      this.priceMult = p4;
   }
   public BasicItemListing(int p0, net.minecraft.world.item.ItemStack p1, int p2, int p3, float p4) {
      this.price = p1;
      this.price2 = null;
      this.forSale = null;
      this.maxTrades = p0;
      this.xp = p2;
      this.priceMult = p4;
   }
   public BasicItemListing(int p0, net.minecraft.world.item.ItemStack p1, int p2, int p3) {
      this.price = p1;
      this.price2 = null;
      this.forSale = null;
      this.maxTrades = p0;
      this.xp = p2;
      this.priceMult = 0.0F;
   }
   public net.minecraft.world.item.trading.MerchantOffer getOffer(net.minecraft.world.entity.Entity p0, net.minecraft.util.RandomSource p1) {
      return (net.minecraft.world.item.trading.MerchantOffer)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.trading.MerchantOffer.class, this, BasicItemListing.class, "net/neoforged/neoforge/common/BasicItemListing", "getOffer");
   }
}
