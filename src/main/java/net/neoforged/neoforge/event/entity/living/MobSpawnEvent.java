package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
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
      private final MobSpawnType spawnType;
      private MobSpawnEvent.PositionCheck.Result result = MobSpawnEvent.PositionCheck.Result.DEFAULT;

      public PositionCheck(Mob mob, ServerLevelAccessor level, MobSpawnType spawnType, BaseSpawner spawner) {
         super(mob, level, mob.getX(), mob.getY(), mob.getZ());
         this.spawnType = spawnType;
         this.spawner = spawner;
      }

      public BaseSpawner getSpawner() {
         return this.spawner;
      }

      public MobSpawnType getSpawnType() {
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

   /** O FinalizeSpawnEvent do Forge. */
   public static class FinalizeSpawn extends MobSpawnEvent implements net.neoforged.bus.api.ICancellableEvent {
      private final FinalizeSpawnEvent event;
      private net.minecraft.nbt.CompoundTag spawnTag;

      public FinalizeSpawn(FinalizeSpawnEvent event) {
         super(event.getEntity(), event.getLevel(), event.getX(), event.getY(), event.getZ());
         this.event = event;
      }

      public net.minecraft.world.DifficultyInstance getDifficulty() {
         return this.event.getDifficulty();
      }

      public void setDifficulty(net.minecraft.world.DifficultyInstance difficulty) {
         this.event.setDifficulty(difficulty);
      }

      public MobSpawnType getSpawnType() {
         return this.event.getSpawnType();
      }

      public net.minecraft.world.entity.SpawnGroupData getSpawnData() {
         return this.event.getSpawnData();
      }

      public void setSpawnData(net.minecraft.world.entity.SpawnGroupData spawnData) {
         this.event.setSpawnData(spawnData);
      }

      public net.minecraft.nbt.CompoundTag getSpawnTag() {
         return this.spawnTag;
      }

      public void setSpawnTag(net.minecraft.nbt.CompoundTag spawnTag) {
         this.spawnTag = spawnTag;
      }

      public BaseSpawner getSpawner() {
         return this.event.getSpawner();
      }

      public void setSpawnCancelled(boolean cancel) {
         this.event.setSpawnCancelled(cancel);
      }

      public boolean isSpawnCancelled() {
         return this.event.isSpawnCancelled();
      }
   }
}
