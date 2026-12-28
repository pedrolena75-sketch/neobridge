package net.neoforged.neoforge.common.ticket;

public class AABBTicket extends net.neoforged.neoforge.common.ticket.SimpleTicket<net.minecraft.world.phys.Vec3> {
   public net.minecraft.world.phys.AABB axisAlignedBB;
   public AABBTicket(net.minecraft.world.phys.AABB p0) {
      this.axisAlignedBB = p0;
   }
   public boolean matches(net.minecraft.world.phys.Vec3 p0) {
      return this.axisAlignedBB.contains(p0);
   }
}
