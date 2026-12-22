package dev.neobridge.capability;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.base.SingleStackStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * Item-contentor de fluido da Fabric API (balde vanilla, tanques de mods Fabric) visto como IFluidHandlerItem do
 * NeoForge. O item vive num slot proprio; encher/esvaziar troca-o (balde vazio &lt;-&gt; balde de agua) e o
 * resultado sai em getContainer(), como no NeoForge.
 */
public final class FabricFluidItemHandler implements IFluidHandlerItem {
   private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;
   private ItemStack stack;
   private final SingleStackStorage slot = new SingleStackStorage() {
      @Override
      protected ItemStack getStack() {
         return FabricFluidItemHandler.this.stack;
      }

      @Override
      protected void setStack(ItemStack stack) {
         FabricFluidItemHandler.this.stack = stack;
      }
   };
   private final ContainerItemContext context = ContainerItemContext.ofSingleSlot(this.slot);

   private FabricFluidItemHandler(ItemStack stack) {
      this.stack = stack.copy();
   }

   /** null se a Fabric API nao conhece este item como contentor de fluido. */
   static IFluidHandlerItem find(ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      }

      FabricFluidItemHandler handler = new FabricFluidItemHandler(stack);
      return handler.storage() == null ? null : handler;
   }

   private Storage<FluidVariant> storage() {
      return this.stack.isEmpty() ? null : FluidStorage.ITEM.find(this.stack, this.context);
   }

   private List<StorageView<FluidVariant>> tanks() {
      List<StorageView<FluidVariant>> list = new ArrayList<>();
      Storage<FluidVariant> storage = this.storage();
      if (storage != null) {
         for (StorageView<FluidVariant> view : storage) {
            list.add(view);
         }
      }

      return list;
   }

   @Override
   public ItemStack getContainer() {
      return this.stack;
   }

   @Override
   public int getTanks() {
      return this.tanks().size();
   }

   @Override
   public FluidStack getFluidInTank(int tank) {
      List<StorageView<FluidVariant>> tanks = this.tanks();
      if (tank < 0 || tank >= tanks.size() || tanks.get(tank).isResourceBlank()) {
         return FluidStack.EMPTY;
      }

      StorageView<FluidVariant> view = tanks.get(tank);
      return NeoFluidStorage.toStack(view.getResource(), (int)Math.min(Integer.MAX_VALUE, view.getAmount() / DROPLETS_PER_MB));
   }

   @Override
   public int getTankCapacity(int tank) {
      List<StorageView<FluidVariant>> tanks = this.tanks();
      return tank >= 0 && tank < tanks.size() ? (int)Math.min(Integer.MAX_VALUE, tanks.get(tank).getCapacity() / DROPLETS_PER_MB) : 0;
   }

   @Override
   public boolean isFluidValid(int tank, FluidStack stack) {
      Storage<FluidVariant> storage = this.storage();
      return storage != null && storage.supportsInsertion();
   }

   @Override
   public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
      Storage<FluidVariant> storage = this.storage();
      if (resource.isEmpty() || storage == null) {
         return 0;
      }

      // simular = transacao abortada: o slot (SnapshotParticipant) volta ao item original
      try (Transaction tx = FabricTransactions.open()) {
         long inserted = storage.insert(resource.neobridge$variant(), resource.getAmount() * DROPLETS_PER_MB, tx);
         if (action.execute()) {
            tx.commit();
         }

         return (int)(inserted / DROPLETS_PER_MB);
      }
   }

   @Override
   public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
      Storage<FluidVariant> storage = this.storage();
      if (resource.isEmpty() || storage == null) {
         return FluidStack.EMPTY;
      }

      FluidVariant variant = resource.neobridge$variant();
      try (Transaction tx = FabricTransactions.open()) {
         long extracted = storage.extract(variant, resource.getAmount() * DROPLETS_PER_MB, tx);
         if (action.execute()) {
            tx.commit();
         }

         return extracted < DROPLETS_PER_MB ? FluidStack.EMPTY : NeoFluidStorage.toStack(variant, (int)(extracted / DROPLETS_PER_MB));
      }
   }

   @Override
   public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
      for (StorageView<FluidVariant> view : this.tanks()) {
         if (!view.isResourceBlank() && view.getAmount() >= DROPLETS_PER_MB) {
            FluidStack wanted = NeoFluidStorage.toStack(view.getResource(), maxDrain);
            FluidStack drained = this.drain(wanted, action);
            if (!drained.isEmpty()) {
               return drained;
            }
         }
      }

      return FluidStack.EMPTY;
   }
}
