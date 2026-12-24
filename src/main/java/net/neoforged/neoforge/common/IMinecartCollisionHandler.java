package net.neoforged.neoforge.common;

public interface IMinecartCollisionHandler {
   public abstract void onEntityCollision(net.minecraft.world.entity.vehicle.AbstractMinecart p0, net.minecraft.world.entity.Entity p1);
   public abstract net.minecraft.world.phys.AABB getCollisionBox(net.minecraft.world.entity.vehicle.AbstractMinecart p0, net.minecraft.world.entity.Entity p1);
   public abstract net.minecraft.world.phys.AABB getMinecartCollisionBox(net.minecraft.world.entity.vehicle.AbstractMinecart p0);
   public abstract net.minecraft.world.phys.AABB getBoundingBox(net.minecraft.world.entity.vehicle.AbstractMinecart p0);
}
