package net.neoforged.neoforge.event.entity;

public class EntityStruckByLightningEvent extends net.neoforged.neoforge.event.entity.EntityEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.entity.LightningBolt lightning;
   public EntityStruckByLightningEvent(net.minecraft.world.entity.Entity p0, net.minecraft.world.entity.LightningBolt p1) {
      super((net.minecraft.world.entity.Entity)null);
      this.lightning = p1;
   }
   public net.minecraft.world.entity.LightningBolt getLightning() {
      return this.lightning;
   }
}
