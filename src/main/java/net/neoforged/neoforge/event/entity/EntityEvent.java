package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.Event;

public abstract class EntityEvent extends Event {
   private final Entity entity;

   public EntityEvent(Entity entity) {
      this.entity = entity;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public static class EntityConstructing extends EntityEvent {
      public EntityConstructing(Entity entity) {
         super(entity);
      }
   }

   public static class EnteringSection extends EntityEvent {
      private final long packedOldPos;
      private final long packedNewPos;

      public EnteringSection(Entity entity, long packedOldPos, long packedNewPos) {
         super(entity);
         this.packedOldPos = packedOldPos;
         this.packedNewPos = packedNewPos;
      }

      public long getPackedOldPos() {
         return this.packedOldPos;
      }

      public long getPackedNewPos() {
         return this.packedNewPos;
      }

      public net.minecraft.core.SectionPos getOldPos() {
         return net.minecraft.core.SectionPos.of(this.packedOldPos);
      }

      public net.minecraft.core.SectionPos getNewPos() {
         return net.minecraft.core.SectionPos.of(this.packedNewPos);
      }

      public boolean didChunkChange() {
         return net.minecraft.core.SectionPos.x(this.packedOldPos) != net.minecraft.core.SectionPos.x(this.packedNewPos)
            || net.minecraft.core.SectionPos.z(this.packedOldPos) != net.minecraft.core.SectionPos.z(this.packedNewPos);
      }
   }

   public static class Size extends EntityEvent {
      private final net.minecraft.world.entity.Pose pose;
      private final net.minecraft.world.entity.EntityDimensions oldSize;
      private net.minecraft.world.entity.EntityDimensions newSize;

      public Size(Entity entity, net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions size) {
         this(entity, pose, size, size);
      }

      public Size(Entity entity, net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions oldSize, net.minecraft.world.entity.EntityDimensions newSize) {
         super(entity);
         this.pose = pose;
         this.oldSize = oldSize;
         this.newSize = newSize;
      }

      public net.minecraft.world.entity.Pose getPose() {
         return this.pose;
      }

      public net.minecraft.world.entity.EntityDimensions getOldSize() {
         return this.oldSize;
      }

      public net.minecraft.world.entity.EntityDimensions getNewSize() {
         return this.newSize;
      }

      public void setNewSize(net.minecraft.world.entity.EntityDimensions size) {
         this.newSize = size;
      }
   }
}
