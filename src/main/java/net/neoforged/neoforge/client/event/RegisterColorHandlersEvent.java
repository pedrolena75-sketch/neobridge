package net.neoforged.neoforge.client.event;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public abstract class RegisterColorHandlersEvent extends Event implements IModBusEvent {
   protected RegisterColorHandlersEvent() {
   }

   public static class Block extends RegisterColorHandlersEvent {
      public Block() {
      }

      public Block(BlockColors blockColors) {
      }

      public BlockColors getBlockColors() {
         return Minecraft.getInstance().getBlockColors();
      }

      public void register(BlockColor blockColor, net.minecraft.world.level.block.Block... blocks) {
         ColorProviderRegistry.BLOCK.register(blockColor, blocks);
      }
   }

   public static class Item extends RegisterColorHandlersEvent {
      public Item() {
      }

      public Item(ItemColors itemColors, BlockColors blockColors) {
      }

      public ItemColors getItemColors() {
         return Minecraft.getInstance().itemColors;
      }

      public BlockColors getBlockColors() {
         return Minecraft.getInstance().getBlockColors();
      }

      public void register(ItemColor itemColor, ItemLike... items) {
         ColorProviderRegistry.ITEM.register(itemColor, items);
      }
   }
}
