package net.neoforged.neoforge.event.entity.living;

public class MobDespawnEvent extends net.neoforged.neoforge.event.entity.living.MobSpawnEvent {
   protected net.neoforged.neoforge.event.entity.living.MobDespawnEvent.Result result = Result.DEFAULT;
   public MobDespawnEvent(net.minecraft.world.entity.Mob p0, net.minecraft.world.level.ServerLevelAccessor p1) {
      super(p0, p1, p0.getX(), p0.getY(), p0.getZ());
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
