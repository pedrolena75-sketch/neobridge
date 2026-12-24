package net.neoforged.neoforge.event.level;

public class ExplosionKnockbackEvent extends net.neoforged.neoforge.event.level.ExplosionEvent {
   private net.minecraft.world.entity.Entity entity;
   private net.minecraft.world.phys.Vec3 knockbackVelocity;
   public ExplosionKnockbackEvent(net.minecraft.world.level.Level p0, net.minecraft.world.level.Explosion p1, net.minecraft.world.entity.Entity p2, net.minecraft.world.phys.Vec3 p3) {
      super((net.minecraft.world.level.Level)null, (net.minecraft.world.level.Explosion)null);
      this.entity = p2;
   }
   public java.util.List<net.minecraft.core.BlockPos> getAffectedBlocks() {
      return (java.util.List<net.minecraft.core.BlockPos>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, ExplosionKnockbackEvent.class, "net/neoforged/neoforge/event/level/ExplosionKnockbackEvent", "getAffectedBlocks");
   }
   public net.minecraft.world.entity.Entity getAffectedEntity() {
      return (net.minecraft.world.entity.Entity)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.Entity.class, this, ExplosionKnockbackEvent.class, "net/neoforged/neoforge/event/level/ExplosionKnockbackEvent", "getAffectedEntity");
   }
   public net.minecraft.world.phys.Vec3 getKnockbackVelocity() {
      return this.knockbackVelocity;
   }
   public void setKnockbackVelocity(net.minecraft.world.phys.Vec3 p0) {
      this.knockbackVelocity = p0;
   }
}
