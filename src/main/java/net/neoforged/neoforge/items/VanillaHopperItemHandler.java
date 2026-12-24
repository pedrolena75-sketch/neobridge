package net.neoforged.neoforge.items;

public class VanillaHopperItemHandler extends net.neoforged.neoforge.items.wrapper.InvWrapper {
   private net.minecraft.world.level.block.entity.HopperBlockEntity hopper;
   public VanillaHopperItemHandler(net.minecraft.world.level.block.entity.HopperBlockEntity p0) {
      super((net.minecraft.world.Container)null);
      this.hopper = p0;
   }
   public net.minecraft.world.item.ItemStack insertItem(int p0, net.minecraft.world.item.ItemStack p1, boolean p2) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, VanillaHopperItemHandler.class, "net/neoforged/neoforge/items/VanillaHopperItemHandler", "insertItem");
   }
}
