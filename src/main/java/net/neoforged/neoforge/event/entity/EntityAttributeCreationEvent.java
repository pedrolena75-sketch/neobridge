/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.entity;

import java.util.Map;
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
