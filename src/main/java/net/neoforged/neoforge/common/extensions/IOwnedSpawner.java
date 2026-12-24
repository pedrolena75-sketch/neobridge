package net.neoforged.neoforge.common.extensions;

public interface IOwnedSpawner {
   public abstract com.mojang.datafixers.util.Either<net.minecraft.world.level.block.entity.BlockEntity, net.minecraft.world.entity.Entity> getOwner();
}
