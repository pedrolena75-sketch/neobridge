package dev.neobridge.capability;

import dev.neobridge.NeoBridge;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.capabilities.Capability;
import net.neoforged.neoforge.common.capabilities.CapabilityManager;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * O caminho de volta: os blocos e itens dos mods Forge passam a responder as capabilities do NeoForge, e dai o
 * FabricExports leva-os a Transfer API do Fabric. Sem isto um mod Forge podia puxar itens de toda a gente, mas ninguem
 * conseguia puxar itens dele.
 */
public final class ForgeCapExports {
   private ForgeCapExports() {
   }

   public static void install(RegisterCapabilitiesEvent event, Set<String> forgeMods) {
      if (forgeMods.isEmpty()) {
         return;
      }

      List<Block> blocks = new ArrayList<>();
      for (Block block : BuiltInRegistries.BLOCK) {
         if (forgeMods.contains(BuiltInRegistries.BLOCK.getKey(block).getNamespace()) && block.defaultBlockState().hasBlockEntity()) {
            blocks.add(block);
         }
      }

      List<Item> items = new ArrayList<>();
      for (Item item : BuiltInRegistries.ITEM) {
         if (forgeMods.contains(BuiltInRegistries.ITEM.getKey(item).getNamespace())) {
            items.add(item);
         }
      }

      Block[] blockArray = blocks.toArray(Block[]::new);
      registerBlocks(event, Capabilities.ItemHandler.BLOCK, IItemHandler.class, blockArray);
      registerBlocks(event, Capabilities.FluidHandler.BLOCK, IFluidHandler.class, blockArray);
      registerBlocks(event, Capabilities.EnergyStorage.BLOCK, IEnergyStorage.class, blockArray);
      registerItems(event, Capabilities.ItemHandler.ITEM, IItemHandler.class, items);
      registerItems(event, Capabilities.FluidHandler.ITEM, IFluidHandlerItem.class, items);
      registerItems(event, Capabilities.EnergyStorage.ITEM, IEnergyStorage.class, items);
      NeoBridge.LOG.info("Capabilities dos mods Forge expostas: {} bloco(s) e {} item(s)", blocks.size(), items.size());
   }

   private static <T> void registerBlocks(RegisterCapabilitiesEvent event, BlockCapability<T, Direction> capability, Class<T> type, Block[] blocks) {
      Capability<T> forge = CapabilityManager.of(type);
      event.registerBlock(
         capability, (level, pos, state, blockEntity, side) -> blockEntity == null ? null : ForgeCaps.provided(blockEntity, forge, side), blocks
      );
   }

   private static <T> void registerItems(RegisterCapabilitiesEvent event, ItemCapability<T, Void> capability, Class<T> type, List<Item> items) {
      Capability<T> forge = CapabilityManager.of(type);
      event.registerItem(capability, (stack, context) -> ForgeCaps.provided(stack, forge, null), items.toArray(Item[]::new));
   }
}
