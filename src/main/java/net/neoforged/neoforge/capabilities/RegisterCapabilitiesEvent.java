/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.capabilities;

import java.util.Objects;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterCapabilitiesEvent extends Event implements IModBusEvent {
   public <T, C> void registerBlock(BlockCapability<T, C> capability, IBlockCapabilityProvider<T, C> provider, Block... blocks) {
      for (Block block : blocks) {
         capability.addProvider(provider, block);
      }
   }

   @SuppressWarnings("unchecked")
   public <T, C, BE extends BlockEntity> void registerBlockEntity(
      BlockCapability<T, C> capability, BlockEntityType<BE> blockEntityType, ICapabilityProvider<? super BE, C, T> provider
   ) {
      IBlockCapabilityProvider<T, C> adapted = (level, pos, state, blockEntity, context) -> blockEntity != null && blockEntity.getType() == blockEntityType
         ? ((ICapabilityProvider<BE, C, T>)provider).getCapability((BE)blockEntity, context)
         : null;

      for (Block block : blockEntityType.validBlocks) {
         capability.addProvider(adapted, block);
      }
   }

   @SuppressWarnings("unchecked")
   public <T, C, E extends Entity> void registerEntity(EntityCapability<T, C> capability, EntityType<E> entityType, ICapabilityProvider<? super E, C, T> provider) {
      capability.addProvider(entityType, (ICapabilityProvider<Entity, C, T>)provider);
   }

   public <T, C> void registerItem(ItemCapability<T, C> capability, ICapabilityProvider<ItemStack, C, T> provider, ItemLike... items) {
      for (ItemLike item : items) {
         capability.addProvider(item.asItem(), provider);
      }
   }

   public void setProxyable(BlockCapability<?, ?> capability) {
   }

   public void setNonProxyable(BlockCapability<?, ?> capability) {
   }

   public boolean isBlockRegistered(BlockCapability<?, ?> capability, Block block) {
      return capability.hasProvider(block);
   }

   public boolean isEntityRegistered(EntityCapability<?, ?> capability, EntityType<?> entityType) {
      return capability.hasProvider(entityType);
   }

   public boolean isItemRegistered(ItemCapability<?, ?> capability, ItemLike item) {
      return capability.hasProvider(item.asItem());
   }
}
