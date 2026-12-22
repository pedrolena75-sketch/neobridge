package dev.neobridge.capability;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Um Storage&lt;ItemVariant&gt; do Fabric visto como IItemHandler do NeoForge. */
public final class FabricItemHandler implements IItemHandler {
   private final Storage<ItemVariant> storage;
   private List<StorageView<ItemVariant>> views = List.of();

   public FabricItemHandler(Storage<ItemVariant> storage) {
      this.storage = storage;
   }

   public Storage<ItemVariant> storage() {
      return this.storage;
   }

   private StorageView<ItemVariant> view(int slot) {
      if (this.storage instanceof SlottedStorage<ItemVariant> slotted) {
         return slot >= 0 && slot < slotted.getSlotCount() ? slotted.getSlot(slot) : null;
      } else {
         return slot >= 0 && slot < this.views.size() ? this.views.get(slot) : null;
      }
   }

   @Override
   public int getSlots() {
      if (this.storage instanceof SlottedStorage<ItemVariant> slotted) {
         return slotted.getSlotCount();
      }

      List<StorageView<ItemVariant>> list = new ArrayList<>();
      for (StorageView<ItemVariant> v : this.storage.nonEmptyViews()) {
         list.add(v);
      }

      this.views = list;
      // um slot extra vazio para que codigo NeoForge consiga inserir em storages sem slots fixos
      return list.size() + 1;
   }

   @Override
   public ItemStack getStackInSlot(int slot) {
      StorageView<ItemVariant> v = this.view(slot);
      if (v != null && !v.isResourceBlank() && v.getAmount() > 0L) {
         return v.getResource().toStack((int)Math.min(Integer.MAX_VALUE, v.getAmount()));
      }

      return ItemStack.EMPTY;
   }

   @Override
   public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (stack.isEmpty() || !this.storage.supportsInsertion()) {
         return stack;
      }

      ItemVariant variant = ItemVariant.of(stack);
      long inserted;
      try (Transaction tx = FabricTransactions.open()) {
         StorageView<ItemVariant> v = this.view(slot);
         if (this.storage instanceof SlottedStorage<ItemVariant> slotted && v != null) {
            inserted = slotted.getSlot(slot).insert(variant, stack.getCount(), tx);
         } else {
            inserted = this.storage.insert(variant, stack.getCount(), tx);
         }

         if (!simulate) {
            tx.commit();
         }
      }

      return inserted <= 0L ? stack : stack.copyWithCount(stack.getCount() - (int)inserted);
   }

   @Override
   public ItemStack extractItem(int slot, int amount, boolean simulate) {
      StorageView<ItemVariant> v = this.view(slot);
      if (amount <= 0 || v == null || v.isResourceBlank()) {
         return ItemStack.EMPTY;
      }

      ItemVariant variant = v.getResource();
      long extracted;
      try (Transaction tx = FabricTransactions.open()) {
         extracted = v.extract(variant, Math.min(amount, variant.getItem().getDefaultMaxStackSize()), tx);
         if (!simulate) {
            tx.commit();
         }
      }

      return extracted <= 0L ? ItemStack.EMPTY : variant.toStack((int)extracted);
   }

   @Override
   public int getSlotLimit(int slot) {
      StorageView<ItemVariant> v = this.view(slot);
      return v == null ? 64 : (int)Math.min(Integer.MAX_VALUE, v.getCapacity());
   }

   @Override
   public boolean isItemValid(int slot, ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      }

      try (Transaction tx = FabricTransactions.open()) {
         return this.storage.insert(ItemVariant.of(stack), 1L, tx) > 0L;
      }
   }
}
