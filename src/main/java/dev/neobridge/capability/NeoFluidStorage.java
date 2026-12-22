package dev.neobridge.capability;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Um IFluidHandler do NeoForge visto como Storage&lt;FluidVariant&gt; do Fabric (mB -> gotas). */
public final class NeoFluidStorage implements Storage<FluidVariant> {
   private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;
   private final IFluidHandler handler;
   private final Object owner;

   private NeoFluidStorage(IFluidHandler handler, Object owner) {
      this.handler = handler;
      this.owner = owner;
   }

   public static Storage<FluidVariant> of(IFluidHandler handler, Object owner) {
      if (handler == null) {
         return null;
      }

      return handler instanceof FabricFluidHandler fabric ? fabric.storage() : new NeoFluidStorage(handler, owner != null ? owner : handler);
   }

   static FluidStack toStack(FluidVariant variant, int mb) {
      return new FluidStack(variant.getFluid().builtInRegistryHolder(), mb, variant.getComponents());
   }

   @Override
   public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      int mb = (int)Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
      if (mb <= 0) {
         return 0L;
      }

      int filled = this.handler.fill(toStack(resource, mb), IFluidHandler.FluidAction.SIMULATE);
      // tanque -1: o IFluidHandler decide sozinho em que tanque enche
      if (filled <= 0 || !DeferredOps.claim(transaction, this.owner, -1)) {
         return 0L;
      }

      DeferredOps.onCommit(transaction, () -> this.handler.fill(toStack(resource, filled), IFluidHandler.FluidAction.EXECUTE));
      return filled * DROPLETS_PER_MB;
   }

   @Override
   public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      int mb = (int)Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
      if (mb <= 0) {
         return 0L;
      }

      FluidStack drained = this.handler.drain(toStack(resource, mb), IFluidHandler.FluidAction.SIMULATE);
      if (drained.isEmpty() || !DeferredOps.claim(transaction, this.owner, -2)) {
         return 0L;
      }

      int amount = drained.getAmount();
      DeferredOps.onCommit(transaction, () -> this.handler.drain(toStack(resource, amount), IFluidHandler.FluidAction.EXECUTE));
      return amount * DROPLETS_PER_MB;
   }

   @Override
   public Iterator<StorageView<FluidVariant>> iterator() {
      List<StorageView<FluidVariant>> tanks = new ArrayList<>();
      for (int i = 0; i < this.handler.getTanks(); i++) {
         tanks.add(new Tank(i));
      }

      return tanks.iterator();
   }

   private final class Tank implements StorageView<FluidVariant> {
      private final int tank;

      Tank(int tank) {
         this.tank = tank;
      }

      @Override
      public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
         // drenar por tipo de fluido: o IFluidHandler nao deixa escolher o tanque
         return resource.equals(this.getResource()) ? NeoFluidStorage.this.extract(resource, maxAmount, transaction) : 0L;
      }

      @Override
      public boolean isResourceBlank() {
         return NeoFluidStorage.this.handler.getFluidInTank(this.tank).isEmpty();
      }

      @Override
      public FluidVariant getResource() {
         FluidStack stack = NeoFluidStorage.this.handler.getFluidInTank(this.tank);
         return stack.isEmpty() ? FluidVariant.blank() : stack.neobridge$variant();
      }

      @Override
      public long getAmount() {
         return NeoFluidStorage.this.handler.getFluidInTank(this.tank).getAmount() * DROPLETS_PER_MB;
      }

      @Override
      public long getCapacity() {
         return NeoFluidStorage.this.handler.getTankCapacity(this.tank) * DROPLETS_PER_MB;
      }
   }
}
