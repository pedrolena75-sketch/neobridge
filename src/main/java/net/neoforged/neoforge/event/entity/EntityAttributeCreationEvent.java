package net.neoforged.neoforge.event.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class EntityAttributeCreationEvent extends Event implements IModBusEvent {
   public void put(EntityType<? extends LivingEntity> entity, AttributeSupplier map) {
      FabricDefaultAttributeRegistry.register(entity, map);
   }

   public boolean has(EntityType<? extends LivingEntity> entity) {
      return DefaultAttributes.hasSupplier(entity);
   }
}
