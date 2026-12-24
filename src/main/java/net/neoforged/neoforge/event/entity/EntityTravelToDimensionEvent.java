package net.neoforged.neoforge.event.entity;

public class EntityTravelToDimensionEvent extends net.neoforged.neoforge.event.entity.EntityEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
   public EntityTravelToDimensionEvent(net.minecraft.world.entity.Entity p0, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p1) {
      super((net.minecraft.world.entity.Entity)null);
      this.dimension = p1;
   }
   public net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> getDimension() {
      return this.dimension;
   }
}
