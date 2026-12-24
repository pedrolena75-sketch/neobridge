package net.neoforged.neoforge.event.level;

public abstract class ExplosionEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.world.level.Level level;
   private net.minecraft.world.level.Explosion explosion;
   public ExplosionEvent(net.minecraft.world.level.Level p0, net.minecraft.world.level.Explosion p1) {
      this.level = p0;
      this.explosion = p1;
   }
   public net.minecraft.world.level.Level getLevel() {
      return this.level;
   }
   public net.minecraft.world.level.Explosion getExplosion() {
      return this.explosion;
   }

   public static class Detonate extends net.neoforged.neoforge.event.level.ExplosionEvent {
      private java.util.List<net.minecraft.world.entity.Entity> entityList;
      public Detonate(net.minecraft.world.level.Level p0, net.minecraft.world.level.Explosion p1, java.util.List<net.minecraft.world.entity.Entity> p2) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.world.level.Explosion)null);
         this.entityList = p2;
      }
      public java.util.List<net.minecraft.core.BlockPos> getAffectedBlocks() {
         return null;
      }
      public java.util.List<net.minecraft.world.entity.Entity> getAffectedEntities() {
         return null;
      }
   }

   public static class Start extends net.neoforged.neoforge.event.level.ExplosionEvent implements net.neoforged.bus.api.ICancellableEvent {
      public Start(net.minecraft.world.level.Level p0, net.minecraft.world.level.Explosion p1) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.world.level.Explosion)null);
      }
   }
}
