package net.neoforged.neoforge.fluids;

public class DispenseFluidContainer extends net.minecraft.core.dispenser.DefaultDispenseItemBehavior {
   private static final net.neoforged.neoforge.fluids.DispenseFluidContainer INSTANCE = null;
   private net.minecraft.core.dispenser.DefaultDispenseItemBehavior dispenseBehavior;
   private DispenseFluidContainer() {
      this.dispenseBehavior = null;
   }
   public static net.neoforged.neoforge.fluids.DispenseFluidContainer getInstance() {
      return (net.neoforged.neoforge.fluids.DispenseFluidContainer)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.DispenseFluidContainer.class, null, DispenseFluidContainer.class, "net/neoforged/neoforge/fluids/DispenseFluidContainer", "getInstance");
   }
   public net.minecraft.world.item.ItemStack execute(net.minecraft.core.dispenser.BlockSource p0, net.minecraft.world.item.ItemStack p1) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, DispenseFluidContainer.class, "net/neoforged/neoforge/fluids/DispenseFluidContainer", "execute");
   }
   private net.minecraft.world.item.ItemStack fillContainer(net.minecraft.core.dispenser.BlockSource p0, net.minecraft.world.item.ItemStack p1) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, DispenseFluidContainer.class, "net/neoforged/neoforge/fluids/DispenseFluidContainer", "fillContainer");
   }
   private net.minecraft.world.item.ItemStack dumpContainer(net.minecraft.core.dispenser.BlockSource p0, net.minecraft.world.item.ItemStack p1) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, DispenseFluidContainer.class, "net/neoforged/neoforge/fluids/DispenseFluidContainer", "dumpContainer");
   }
}
