package net.neoforged.neoforge.fluids;

public final class CauldronFluidContent {
   public net.minecraft.world.level.block.Block block;
   public net.minecraft.world.level.material.Fluid fluid;
   public int totalAmount;
   public int maxLevel;
   public net.minecraft.world.level.block.state.properties.IntegerProperty levelProperty;
   private static final java.util.Map<net.minecraft.world.level.block.Block, net.neoforged.neoforge.fluids.CauldronFluidContent> BLOCK_TO_CAULDRON = null;
   private static final java.util.Map<net.minecraft.world.level.material.Fluid, net.neoforged.neoforge.fluids.CauldronFluidContent> FLUID_TO_CAULDRON = null;
   private CauldronFluidContent(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.material.Fluid p1, int p2, int p3, net.minecraft.world.level.block.state.properties.IntegerProperty p4) {
      this.block = p0;
      this.fluid = p1;
      this.totalAmount = p2;
      this.maxLevel = p3;
      this.levelProperty = p4;
   }
   public int currentLevel(net.minecraft.world.level.block.state.BlockState p0) {
      return 0;
   }
   public static net.neoforged.neoforge.fluids.CauldronFluidContent getForBlock(net.minecraft.world.level.block.Block p0) {
      return (net.neoforged.neoforge.fluids.CauldronFluidContent)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.CauldronFluidContent.class, null, CauldronFluidContent.class, "net/neoforged/neoforge/fluids/CauldronFluidContent", "getForBlock");
   }
   public static net.neoforged.neoforge.fluids.CauldronFluidContent getForFluid(net.minecraft.world.level.material.Fluid p0) {
      return (net.neoforged.neoforge.fluids.CauldronFluidContent)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.fluids.CauldronFluidContent.class, null, CauldronFluidContent.class, "net/neoforged/neoforge/fluids/CauldronFluidContent", "getForFluid");
   }
   public static void init() {
   }
   static void register(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.material.Fluid p1, int p2, net.minecraft.world.level.block.state.properties.IntegerProperty p3) {
   }
   public static void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent p0) {
   }
}
