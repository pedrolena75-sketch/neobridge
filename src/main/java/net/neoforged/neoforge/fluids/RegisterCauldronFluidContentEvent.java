package net.neoforged.neoforge.fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterCauldronFluidContentEvent extends Event implements IModBusEvent {
   RegisterCauldronFluidContentEvent() {
   }

   public void register(Block block, Fluid fluid, int totalAmount, IntegerProperty levelProperty) {
      CauldronFluidContent.register(block, fluid, totalAmount, levelProperty);
      // o Fabric passa a conhecer o caldeirao, e com ele os canos dos dois lados
      int maxLevel = CauldronFluidContent.getForBlock(block).maxLevel;
      net.fabricmc.fabric.api.transfer.v1.fluid.CauldronFluidContent.registerCauldron(
         block, fluid, totalAmount * (FluidConstants.BUCKET / FluidType.BUCKET_VOLUME) / maxLevel, levelProperty
      );
   }
}
