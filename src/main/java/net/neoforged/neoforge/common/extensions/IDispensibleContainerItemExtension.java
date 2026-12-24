package net.neoforged.neoforge.common.extensions;

public interface IDispensibleContainerItemExtension {
   public default boolean emptyContents(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.BlockHitResult p3, net.minecraft.world.item.ItemStack p4) {
      return false;
   }
}
