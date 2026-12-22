package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class LivingEntityUseItemEvent extends LivingEvent {
   private final ItemStack item;
   private int duration;

   private LivingEntityUseItemEvent(LivingEntity entity, ItemStack item, int duration) {
      super(entity);
      this.item = item;
      this.setDuration(duration);
   }

   public ItemStack getItem() {
      return this.item;
   }

   public int getDuration() {
      return this.duration;
   }

   public void setDuration(int duration) {
      this.duration = duration;
   }

   public static class Start extends LivingEntityUseItemEvent implements ICancellableEvent {
      public Start(LivingEntity entity, ItemStack item, int duration) {
         super(entity, item, duration);
      }
   }

   public static class Tick extends LivingEntityUseItemEvent implements ICancellableEvent {
      public Tick(LivingEntity entity, ItemStack item, int duration) {
         super(entity, item, duration);
      }
   }

   public static class Stop extends LivingEntityUseItemEvent implements ICancellableEvent {
      public Stop(LivingEntity entity, ItemStack item, int duration) {
         super(entity, item, duration);
      }
   }

   public static class Finish extends LivingEntityUseItemEvent {
      private final ItemStack original;
      private ItemStack result;

      public Finish(LivingEntity entity, ItemStack item, int duration, ItemStack result) {
         super(entity, item, duration);
         this.original = item.copy();
         this.result = result;
      }

      public ItemStack getResultStack() {
         return this.result;
      }

      public void setResultStack(ItemStack result) {
         this.result = result;
      }

      public ItemStack getOriginalStack() {
         return this.original;
      }
   }
}
