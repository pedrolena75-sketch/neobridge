package net.neoforged.neoforge.common;

import java.util.Optional;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/** Troca fixa que os mods juntam no VillagerTradesEvent e no WandererTradesEvent (os mods do MCreator usam so esta). */
public class BasicItemListing implements VillagerTrades.ItemListing {
   protected final ItemStack price;
   protected final ItemStack price2;
   protected final ItemStack forSale;
   protected final int maxTrades;
   protected final int xp;
   protected final float priceMult;

   public BasicItemListing(ItemStack price, ItemStack price2, ItemStack forSale, int maxTrades, int xp, float priceMult) {
      this.price = price;
      this.price2 = price2;
      this.forSale = forSale;
      this.maxTrades = maxTrades;
      this.xp = xp;
      this.priceMult = priceMult;
   }

   public BasicItemListing(ItemStack price, ItemStack forSale, int maxTrades, int xp, float priceMult) {
      this(price, ItemStack.EMPTY, forSale, maxTrades, xp, priceMult);
   }

   public BasicItemListing(int emeralds, ItemStack forSale, int maxTrades, int xp, float priceMult) {
      this(new ItemStack(Items.EMERALD, emeralds), forSale, maxTrades, xp, priceMult);
   }

   public BasicItemListing(int emeralds, ItemStack forSale, int maxTrades, int xp) {
      this(emeralds, forSale, maxTrades, xp, 1.0F);
   }

   @Override
   public MerchantOffer getOffer(Entity trader, RandomSource random) {
      Optional<ItemCost> second = this.price2.isEmpty() ? Optional.empty() : Optional.of(cost(this.price2));
      return new MerchantOffer(cost(this.price), second, this.forSale.copy(), this.maxTrades, this.xp, this.priceMult);
   }

   private static ItemCost cost(ItemStack stack) {
      return new ItemCost(stack.getItemHolder(), stack.getCount(), DataComponentPredicate.EMPTY, stack);
   }
}
