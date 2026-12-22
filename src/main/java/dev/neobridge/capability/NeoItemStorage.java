package dev.neobridge.capability;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Um IItemHandler do NeoForge visto como Storage&lt;ItemVariant&gt; do Fabric (tubos, funis e mods Fabric). */
public final class NeoItemStorage implements SlottedStorage<ItemVariant> {
   private final IItemHandler handler;
   private final Object owner;

   private NeoItemStorage(IItemHandler handler, Object owner) {
      this.handler = handler;
      this.owner = owner;
   }

   /** @param owner identidade estavel do inventario (ex.: List.of(level, pos)); null usa o proprio handler */
   public static Storage<ItemVariant> of(IItemHandler handler, Object owner) {
      if (handler == null) {
         return null;
      }

      return handler instanceof FabricItemHandler fabric ? fabric.storage() : new NeoItemStorage(handler, owner != null ? owner : handler);
   }

   public IItemHandler handler() {
      return this.handler;
   }

   @Override
   public int getSlotCount() {
      return this.handler.getSlots();
   }

   @Override
   public SingleSlotStorage<ItemVariant> getSlot(int slot) {
      return new Slot(slot);
   }

   @Override
   public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      long total = 0L;
      for (int i = 0; i < this.handler.getSlots() && total < maxAmount; i++) {
         total += this.insertSlot(i, resource, maxAmount - total, transaction);
      }

      return total;
   }

   @Override
   public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      long total = 0L;
      for (int i = 0; i < this.handler.getSlots() && total < maxAmount; i++) {
         total += this.extractSlot(i, resource, maxAmount - total, transaction);
      }

      return total;
   }

   @Override
   public Iterator<StorageView<ItemVariant>> iterator() {
      List<StorageView<ItemVariant>> slots = new ArrayList<>();
      for (int i = 0; i < this.handler.getSlots(); i++) {
         slots.add(new Slot(i));
      }

      return slots.iterator();
   }

   long insertSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext tx) {
      int amount = (int)Math.min(maxAmount, resource.getItem().getDefaultMaxStackSize());
      ItemStack stack = resource.toStack(amount);
      ItemStack rest = this.handler.insertItem(slot, stack, true);
      int inserted = amount - rest.getCount();
      if (inserted <= 0 || !DeferredOps.claim(tx, this.owner, slot)) {
         return 0L;
      }

      DeferredOps.onCommit(tx, () -> this.handler.insertItem(slot, resource.toStack(inserted), false));
      return inserted;
   }

   long extractSlot(int slot, ItemVariant resource, long maxAmount, TransactionContext tx) {
      if (!resource.matches(this.handler.getStackInSlot(slot))) {
         return 0L;
      }

      ItemStack simulated = this.handler.extractItem(slot, (int)Math.min(maxAmount, Integer.MAX_VALUE), true);
      if (simulated.isEmpty() || !resource.matches(simulated) || !DeferredOps.claim(tx, this.owner, slot)) {
         return 0L;
      }

      int extracted = simulated.getCount();
      DeferredOps.onCommit(tx, () -> this.handler.extractItem(slot, extracted, false));
      return extracted;
   }

   private final class Slot implements SingleSlotStorage<ItemVariant> {
      private final int slot;

      Slot(int slot) {
         this.slot = slot;
      }

      @Override
      public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
         StoragePreconditions.notBlankNotNegative(resource, maxAmount);
         return NeoItemStorage.this.insertSlot(this.slot, resource, maxAmount, transaction);
      }

      @Override
      public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
         StoragePreconditions.notBlankNotNegative(resource, maxAmount);
         return NeoItemStorage.this.extractSlot(this.slot, resource, maxAmount, transaction);
      }

      @Override
      public boolean isResourceBlank() {
         return NeoItemStorage.this.handler.getStackInSlot(this.slot).isEmpty();
      }

      @Override
      public ItemVariant getResource() {
         return ItemVariant.of(NeoItemStorage.this.handler.getStackInSlot(this.slot));
      }

      @Override
      public long getAmount() {
         return NeoItemStorage.this.handler.getStackInSlot(this.slot).getCount();
      }

      @Override
      public long getCapacity() {
         ItemStack stack = NeoItemStorage.this.handler.getStackInSlot(this.slot);
         int limit = NeoItemStorage.this.handler.getSlotLimit(this.slot);
         return stack.isEmpty() ? limit : Math.min(limit, stack.getMaxStackSize());
      }
   }
}
