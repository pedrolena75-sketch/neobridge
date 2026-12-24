package net.neoforged.neoforge.event.level;

public abstract class PistonEvent extends net.neoforged.neoforge.event.level.BlockEvent {
   private net.minecraft.core.Direction direction;
   private net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType moveType;
   public PistonEvent(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.core.Direction p2, net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType p3) {
      super((net.minecraft.world.level.LevelAccessor)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null);
      this.direction = p2;
      this.moveType = p3;
   }
   public net.minecraft.core.Direction getDirection() {
      return this.direction;
   }
   public net.minecraft.core.BlockPos getFaceOffsetPos() {
      return (net.minecraft.core.BlockPos)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.BlockPos.class, this, PistonEvent.class, "net/neoforged/neoforge/event/level/PistonEvent", "getFaceOffsetPos");
   }
   public net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType getPistonMoveType() {
      return (net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType.class, this, PistonEvent.class, "net/neoforged/neoforge/event/level/PistonEvent", "getPistonMoveType");
   }
   public net.minecraft.world.level.block.piston.PistonStructureResolver getStructureHelper() {
      return (net.minecraft.world.level.block.piston.PistonStructureResolver)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.block.piston.PistonStructureResolver.class, this, PistonEvent.class, "net/neoforged/neoforge/event/level/PistonEvent", "getStructureHelper");
   }

   public enum PistonMoveType {
      EXTEND(false), RETRACT(false);
      public boolean isExtend;
      private PistonMoveType(boolean p0) {
         this.isExtend = p0;
      }
   }

   public static class Post extends net.neoforged.neoforge.event.level.PistonEvent {
      public Post(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.core.Direction p2, net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType p3) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.core.BlockPos)null, (net.minecraft.core.Direction)null, (net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType)null);
      }
   }

   public static class Pre extends net.neoforged.neoforge.event.level.PistonEvent implements net.neoforged.bus.api.ICancellableEvent {
      public Pre(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.core.Direction p2, net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType p3) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.core.BlockPos)null, (net.minecraft.core.Direction)null, (net.neoforged.neoforge.event.level.PistonEvent.PistonMoveType)null);
      }
   }
}
