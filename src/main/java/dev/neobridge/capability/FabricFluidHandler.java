package dev.neobridge.capability;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.component.DataComponentPatch;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Um Storage&lt;FluidVariant&gt; do Fabric visto como IFluidHandler do NeoForge (gotas -> mB). */
public final class FabricFluidHandler implements IFluidHandler {
   private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;
   private final Storage<FluidVariant> storage;

   public FabricFluidHandler(Storage<FluidVariant> storage) {
      this.storage = storage;
   }

   public Storage<FluidVariant> storage() {
      return this.storage;
   }

   private List<StorageView<FluidVariant>> tanks() {
      List<StorageView<FluidVariant>> list = new ArrayList<>();
      for (StorageView<FluidVariant> v : this.storage) {
         list.add(v);
      }

      return list;
   }

   private static int toMb(long droplets) {
      return (int)Math.min(Integer.MAX_VALUE, droplets / DROPLETS_PER_MB);
   }

   private static FluidStack toStack(FluidVariant variant, long droplets) {
      if (variant.isBlank() || droplets < DROPLETS_PER_MB) {
         return FluidStack.EMPTY;
      }

      DataComponentPatch patch = variant.getComponents();
      return new FluidStack(variant.getFluid().builtInRegistryHolder(), toMb(droplets), patch);
   }

   @Override
   public int getTanks() {
      return this.tanks().size();
   }

   @Override
   public FluidStack getFluidInTank(int tank) {
      List<StorageView<FluidVariant>> tanks = this.tanks();
      if (tank < 0 || tank >= tanks.size()) {
         return FluidStack.EMPTY;
      }

      StorageView<FluidVariant> v = tanks.get(tank);
      return toStack(v.getResource(), v.getAmount());
   }

   @Override
   public int getTankCapacity(int tank) {
      List<StorageView<FluidVariant>> tanks = this.tanks();
      return tank >= 0 && tank < tanks.size() ? toMb(tanks.get(tank).getCapacity()) : 0;
   }

   @Override
   public boolean isFluidValid(int tank, FluidStack stack) {
      return this.storage.supportsInsertion();
   }

   @Override
   public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
      if (resource.isEmpty() || !this.storage.supportsInsertion()) {
         return 0;
      }

      try (Transaction tx = FabricTransactions.open()) {
         long inserted = this.storage.insert(resource.neobridge$variant(), resource.getAmount() * DROPLETS_PER_MB, tx);
         if (action.execute()) {
            tx.commit();
         }

         return toMb(inserted);
      }
   }

   @Override
   public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
      if (resource.isEmpty() || !this.storage.supportsExtraction()) {
         return FluidStack.EMPTY;
      }

      FluidVariant variant = resource.neobridge$variant();
      try (Transaction tx = FabricTransactions.open()) {
         long extracted = this.storage.extract(variant, resource.getAmount() * DROPLETS_PER_MB, tx);
         if (action.execute()) {
            tx.commit();
         }

         return toStack(variant, extracted);
      }
   }

   @Override
   public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
      if (maxDrain <= 0 || !this.storage.supportsExtraction()) {
         return FluidStack.EMPTY;
      }

      for (StorageView<FluidVariant> v : this.storage.nonEmptyViews()) {
         FluidVariant variant = v.getResource();
         try (Transaction tx = FabricTransactions.open()) {
            long extracted = this.storage.extract(variant, maxDrain * DROPLETS_PER_MB, tx);
            if (extracted > 0L) {
               if (action.execute()) {
                  tx.commit();
               }

               return toStack(variant, extracted);
            }
         }
      }

      return FluidStack.EMPTY;
   }
}
