package net.neoforged.neoforge.event.entity.item;

import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.ICancellableEvent;

public class ItemExpireEvent extends ItemEvent implements ICancellableEvent {
   private int extraLife;

   public ItemExpireEvent(ItemEntity entityItem) {
      super(entityItem);
   }

   public int getExtraLife() {
      return this.extraLife;
   }

   public void addExtraLife(int extraLife) {
      this.extraLife = extraLife;
   }
}
