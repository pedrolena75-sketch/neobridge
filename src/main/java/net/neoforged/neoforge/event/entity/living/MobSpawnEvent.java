package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.event.entity.EntityEvent;

public abstract class MobSpawnEvent extends EntityEvent {
   private final ServerLevelAccessor level;
   private final double x;
   private final double y;
   private final double z;

   protected MobSpawnEvent(Mob mob, ServerLevelAccessor level, double x, double y, double z) {
      super(mob);
      this.level = level;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   @Override
   public Mob getEntity() {
      return (Mob)super.getEntity();
   }

   public ServerLevelAccessor getLevel() {
      return this.level;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public double getZ() {
      return this.z;
   }

   public static class PositionCheck extends MobSpawnEvent {
      private final BaseSpawner spawner;
      private final EntitySpawnReason spawnType;
      private MobSpawnEvent.PositionCheck.Result result = MobSpawnEvent.PositionCheck.Result.DEFAULT;

      public PositionCheck(Mob mob, ServerLevelAccessor level, EntitySpawnReason spawnType, BaseSpawner spawner) {
         super(mob, level, mob.getX(), mob.getY(), mob.getZ());
         this.spawnType = spawnType;
         this.spawner = spawner;
      }

      public BaseSpawner getSpawner() {
         return this.spawner;
      }

      public EntitySpawnReason getSpawnType() {
         return this.spawnType;
      }

      public void setResult(MobSpawnEvent.PositionCheck.Result result) {
         this.result = result;
      }

      public MobSpawnEvent.PositionCheck.Result getResult() {
         return this.result;
      }

      public enum Result {
         SUCCEED,
         DEFAULT,
         FAIL;
      }
   }
}
