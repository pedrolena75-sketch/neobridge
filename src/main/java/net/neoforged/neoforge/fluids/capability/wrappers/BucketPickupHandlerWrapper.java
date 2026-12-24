package net.neoforged.neoforge.fluids.capability.wrappers;

public class BucketPickupHandlerWrapper implements net.neoforged.neoforge.fluids.capability.IFluidHandler {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   protected net.minecraft.world.entity.player.Player player;
   protected net.minecraft.world.level.block.BucketPickup bucketPickupHandler;
   protected net.minecraft.world.level.Level world;
   protected net.minecraft.core.BlockPos blockPos;
   public BucketPickupHandlerWrapper(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.block.BucketPickup p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3) {
      this.player = p0;
      this.bucketPickupHandler = p1;
      this.world = p2;
      this.blockPos = p3;
   }
   public int getTanks() {
      return 0;
   }
   public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int p0) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, BucketPickupHandlerWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/BucketPickupHandlerWrapper", "getFluidInTank");
   }
   public int getTankCapacity(int p0) {
      return 0;
   }
   public boolean isFluidValid(int p0, net.neoforged.neoforge.fluids.FluidStack p1) {
      return false;
   }
   public int fill(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return 0;
   }
   public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, BucketPickupHandlerWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/BucketPickupHandlerWrapper", "drain");
   }
   public net.neoforged.neoforge.fluids.FluidStack drain(int p0, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction p1) {
      return (net.neoforged.neoforge.fluids.FluidStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.FluidStack.class, this, BucketPickupHandlerWrapper.class, "net/neoforged/neoforge/fluids/capability/wrappers/BucketPickupHandlerWrapper", "drain");
   }
}
