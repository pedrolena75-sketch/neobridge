package net.neoforged.neoforge.event.entity;

public class EntityAttributeModificationEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.Map<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>, net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> entityAttributes;
   private java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>> entityTypes;
   public EntityAttributeModificationEvent(java.util.Map<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>, net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder> p0) {
      this.entityAttributes = p0;
      this.entityTypes = null;
   }
   public void add(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity> p0, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> p1, double p2) {
   }
   public void add(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity> p0, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> p1) {
   }
   public boolean has(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity> p0, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> p1) {
      return false;
   }
   public java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>> getTypes() {
      return (java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, EntityAttributeModificationEvent.class, "net/neoforged/neoforge/event/entity/EntityAttributeModificationEvent", "getTypes");
   }
}
