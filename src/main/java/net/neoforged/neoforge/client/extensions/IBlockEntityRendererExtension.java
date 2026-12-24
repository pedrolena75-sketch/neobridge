package net.neoforged.neoforge.client.extensions;

public interface IBlockEntityRendererExtension<T extends net.minecraft.world.level.block.entity.BlockEntity> {
   public default net.minecraft.world.phys.AABB getRenderBoundingBox(T p0) {
      return null;
   }
}
