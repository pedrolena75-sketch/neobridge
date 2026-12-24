package net.neoforged.neoforge.event.entity.living;

public class MobDespawnEvent extends net.neoforged.neoforge.event.entity.living.MobSpawnEvent {
   protected net.neoforged.neoforge.event.entity.living.MobDespawnEvent.Result result;
   public MobDespawnEvent(net.minecraft.world.entity.Mob p0, net.minecraft.world.level.ServerLevelAccessor p1) {
      super((net.minecraft.world.entity.Mob)null, (net.minecraft.world.level.ServerLevelAccessor)null, 0.0D, 0.0D, 0.0D);
   }
   public void setResult(net.neoforged.neoforge.event.entity.living.MobDespawnEvent.Result p0) {
      this.result = p0;
   }
   public net.neoforged.neoforge.event.entity.living.MobDespawnEvent.Result getResult() {
      return this.result;
   }

   public enum Result {
      ALLOW, DEFAULT, DENY;
      private Result() {
      }
   }
}
