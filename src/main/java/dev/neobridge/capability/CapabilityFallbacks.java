package dev.neobridge.capability;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BaseCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.PlayerInvWrapper;

/**
 * O que o NeoForge registra sozinho para blocos e entidades vanilla. Aqui vem da Transfer API do Fabric,
 * que ja cobre baus vanilla e inventarios/tanques de mods Fabric.
 */
public final class CapabilityFallbacks {
   private CapabilityFallbacks() {
   }

   @SuppressWarnings("unchecked")
   public static <T, C> T block(BaseCapability<T, C> cap, Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
      try {
         Direction side = context instanceof Direction d ? d : null;
         if (cap == Capabilities.ItemHandler.BLOCK) {
            Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, state, blockEntity, side);
            if (storage instanceof NeoItemStorage neo) {
               return (T)neo.handler();
            }

            return storage == null ? null : (T)new FabricItemHandler(storage);
         }

         if (cap == Capabilities.EnergyStorage.BLOCK) {
            return (T)RebornEnergyBridge.find(level, pos, state, blockEntity, side);
         }

         if (cap == Capabilities.FluidHandler.BLOCK) {
            Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, pos, state, blockEntity, side);
            return storage == null ? null : (T)new FabricFluidHandler(storage);
         }
      } catch (RuntimeException e) {
         dev.neobridge.NeoBridge.LOG.debug("Fallback de capability {} em {} falhou", cap.name(), pos, e);
      }

      return null;
   }

   @SuppressWarnings("unchecked")
   public static <T, C> T entity(BaseCapability<T, C> cap, Entity entity, C context) {
      if (cap == Capabilities.ItemHandler.ENTITY || cap == Capabilities.ItemHandler.ENTITY_AUTOMATION) {
         if (entity instanceof Player player) {
            return (T)new PlayerInvWrapper(player.getInventory());
         }

         if (entity instanceof Container container) {
            return (T)new InvWrapper(container);
         }
      }

      return null;
   }

   /** Itens sem provider NeoForge: contentores de fluido da Fabric API (baldes vanilla, tanques de mods Fabric). */
   @SuppressWarnings("unchecked")
   public static <T, C> T item(BaseCapability<T, C> cap, net.minecraft.world.item.ItemStack stack, C context) {
      try {
         if (cap == Capabilities.FluidHandler.ITEM) {
            return (T)FabricFluidItemHandler.find(stack);
         }
      } catch (RuntimeException e) {
         dev.neobridge.NeoBridge.LOG.debug("Fallback de capability {} para {} falhou", cap.name(), stack, e);
      }

      return null;
   }
}
