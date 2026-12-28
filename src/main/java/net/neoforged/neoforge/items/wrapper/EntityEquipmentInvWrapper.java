package net.neoforged.neoforge.items.wrapper;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** O equipamento de uma entidade visto como inventario. */
public abstract class EntityEquipmentInvWrapper implements IItemHandlerModifiable {
   protected final LivingEntity entity;
   protected final List<EquipmentSlot> slots;

   public EntityEquipmentInvWrapper(LivingEntity entity, EquipmentSlot.Type slotType) {
      this.entity = entity;
      this.slots = Arrays.stream(EquipmentSlot.values()).filter(slot -> slot.getType() == slotType).toList();
   }

   @Override
   public int getSlots() {
      return this.slots.size();
   }

   @Override
   public ItemStack getStackInSlot(int slot) {
      return this.entity.getItemBySlot(this.validateSlotIndex(slot));
   }

   @Override
   public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      EquipmentSlot equipmentSlot = this.validateSlotIndex(slot);
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }
      ItemStack existing = this.entity.getItemBySlot(equipmentSlot);
      if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(stack, existing)) {
         return stack;
      }
      int inserted = Math.min(stack.getCount(), this.getStackLimit(slot, stack) - existing.getCount());
      if (inserted <= 0) {
         return stack;
      }
      if (!simulate) {
         this.entity.setItemSlot(equipmentSlot, stack.copyWithCount(existing.getCount() + inserted));
      }
      return ItemHandlerHelper.copyStackWithSize(stack, stack.getCount() - inserted);
   }

   @Override
   public ItemStack extractItem(int slot, int amount, boolean simulate) {
      EquipmentSlot equipmentSlot = this.validateSlotIndex(slot);
      ItemStack existing = this.entity.getItemBySlot(equipmentSlot);
      if (amount <= 0 || existing.isEmpty()) {
         return ItemStack.EMPTY;
      }
      ItemStack taken = existing.copyWithCount(Math.min(amount, existing.getCount()));
      if (!simulate) {
         int left = existing.getCount() - taken.getCount();
         this.entity.setItemSlot(equipmentSlot, left == 0 ? ItemStack.EMPTY : existing.copyWithCount(left));
      }
      return taken;
   }

   @Override
   public int getSlotLimit(int slot) {
      return this.validateSlotIndex(slot).isArmor() ? 1 : 64;
   }

   protected int getStackLimit(int slot, ItemStack stack) {
      return Math.min(this.getSlotLimit(slot), stack.getMaxStackSize());
   }

   @Override
   public void setStackInSlot(int slot, ItemStack stack) {
      EquipmentSlot equipmentSlot = this.validateSlotIndex(slot);
      if (!ItemStack.matches(this.entity.getItemBySlot(equipmentSlot), stack)) {
         this.entity.setItemSlot(equipmentSlot, stack);
      }
   }

   @Override
   public boolean isItemValid(int slot, ItemStack stack) {
      return true;
   }

   protected EquipmentSlot validateSlotIndex(int slot) {
      if (slot < 0 || slot >= this.slots.size()) {
         throw new IllegalArgumentException("Slot invalido: " + slot + " (ha " + this.slots.size() + ")");
      }
      return this.slots.get(slot);
   }
}
