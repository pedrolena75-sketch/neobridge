package net.neoforged.neoforge.event.entity.item;

import net.minecraft.world.entity.item.ItemEntity;

public class ItemExpireEvent extends ItemEvent {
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
