package net.neoforged.neoforge.items.wrapper;

public abstract class EntityEquipmentInvWrapper implements net.neoforged.neoforge.items.IItemHandlerModifiable {
   protected net.minecraft.world.entity.LivingEntity entity;
   protected java.util.List<net.minecraft.world.entity.EquipmentSlot> slots;
   public EntityEquipmentInvWrapper(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.entity.EquipmentSlot.Type p1) {
      this.entity = p0;
      this.slots = null;
   }
   public int getSlots() {
      return 0;
   }
   public net.minecraft.world.item.ItemStack getStackInSlot(int p0) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, EntityEquipmentInvWrapper.class, "net/neoforged/neoforge/items/wrapper/EntityEquipmentInvWrapper", "getStackInSlot");
   }
   public net.minecraft.world.item.ItemStack insertItem(int p0, net.minecraft.world.item.ItemStack p1, boolean p2) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, EntityEquipmentInvWrapper.class, "net/neoforged/neoforge/items/wrapper/EntityEquipmentInvWrapper", "insertItem");
   }
   public net.minecraft.world.item.ItemStack extractItem(int p0, int p1, boolean p2) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, EntityEquipmentInvWrapper.class, "net/neoforged/neoforge/items/wrapper/EntityEquipmentInvWrapper", "extractItem");
   }
   public int getSlotLimit(int p0) {
      return 0;
   }
   protected int getStackLimit(int p0, net.minecraft.world.item.ItemStack p1) {
      return 0;
   }
   public void setStackInSlot(int p0, net.minecraft.world.item.ItemStack p1) {
   }
   public boolean isItemValid(int p0, net.minecraft.world.item.ItemStack p1) {
      return false;
   }
   protected net.minecraft.world.entity.EquipmentSlot validateSlotIndex(int p0) {
      return (net.minecraft.world.entity.EquipmentSlot)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.EquipmentSlot.class, this, EntityEquipmentInvWrapper.class, "net/neoforged/neoforge/items/wrapper/EntityEquipmentInvWrapper", "validateSlotIndex");
   }
}
