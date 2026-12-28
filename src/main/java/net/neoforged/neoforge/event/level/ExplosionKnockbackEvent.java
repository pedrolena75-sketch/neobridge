package net.neoforged.neoforge.event.level;

public class ExplosionKnockbackEvent extends net.neoforged.neoforge.event.level.ExplosionEvent {
   private net.minecraft.world.entity.Entity entity;
   private net.minecraft.world.phys.Vec3 knockbackVelocity;
   public ExplosionKnockbackEvent(net.minecraft.world.level.Level p0, net.minecraft.world.level.Explosion p1, net.minecraft.world.entity.Entity p2, net.minecraft.world.phys.Vec3 p3) {
      super(p0, p1);
      this.entity = p2;
      this.knockbackVelocity = p3;
   }
   public java.util.List<net.minecraft.core.BlockPos> getAffectedBlocks() {
      return this.getExplosion().getToBlow();
   }
   public net.minecraft.world.entity.Entity getAffectedEntity() {
      return this.entity;
   }
   public net.minecraft.world.phys.Vec3 getKnockbackVelocity() {
      return this.knockbackVelocity;
   }
   public void setKnockbackVelocity(net.minecraft.world.phys.Vec3 p0) {
      this.knockbackVelocity = p0;
   }
}
