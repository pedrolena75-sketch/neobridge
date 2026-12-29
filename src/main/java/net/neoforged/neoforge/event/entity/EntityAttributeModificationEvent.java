/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** Junta atributos a entidades que ja existem, do jogo ou de outros mods. */
public class EntityAttributeModificationEvent extends Event implements IModBusEvent {
   private final Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> entityAttributes;
   private final List<EntityType<? extends LivingEntity>> entityTypes;

   @SuppressWarnings("unchecked")
   public EntityAttributeModificationEvent(Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> entityAttributes) {
      this.entityAttributes = entityAttributes;
      this.entityTypes = BuiltInRegistries.ENTITY_TYPE
         .stream()
         .filter(DefaultAttributes::hasSupplier)
         .<EntityType<? extends LivingEntity>>map(type -> (EntityType<? extends LivingEntity>)type)
         .toList();
   }

   public void add(EntityType<? extends LivingEntity> entityType, Holder<Attribute> attribute, double value) {
      this.builder(entityType).add(attribute, value);
   }

   public void add(EntityType<? extends LivingEntity> entityType, Holder<Attribute> attribute) {
      this.add(entityType, attribute, attribute.value().getDefaultValue());
   }

   private AttributeSupplier.Builder builder(EntityType<? extends LivingEntity> entityType) {
      return this.entityAttributes.computeIfAbsent(entityType, type -> new AttributeSupplier.Builder());
   }

   public boolean has(EntityType<? extends LivingEntity> entityType, Holder<Attribute> attribute) {
      AttributeSupplier.Builder added = this.entityAttributes.get(entityType);
      return DefaultAttributes.getSupplier(entityType).hasAttribute(attribute) || added != null && added.build().hasAttribute(attribute);
   }

   /** Junta aos atributos de cada entidade os que os mods pediram. Chamado depois de o evento passar por todos. */
   public static void apply(Map<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> added) {
      added.forEach((type, builder) -> {
         Map<Holder<Attribute>, AttributeInstance> all = new HashMap<>(DefaultAttributes.getSupplier(type).instances);
         all.putAll(builder.build().instances);
         FabricDefaultAttributeRegistry.register(type, new AttributeSupplier(all));
      });
   }

   public List<EntityType<? extends LivingEntity>> getTypes() {
      return this.entityTypes;
   }
}
