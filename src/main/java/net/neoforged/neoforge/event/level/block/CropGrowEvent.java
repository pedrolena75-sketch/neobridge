package net.neoforged.neoforge.event.level.block;

public abstract class CropGrowEvent extends net.neoforged.neoforge.event.level.BlockEvent {
   public CropGrowEvent(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
      super((net.minecraft.world.level.LevelAccessor)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null);
   }

   public static class Post extends net.neoforged.neoforge.event.level.block.CropGrowEvent {
      private net.minecraft.world.level.block.state.BlockState originalState;
      public Post(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.block.state.BlockState p3) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null);
         this.originalState = p2;
      }
      public net.minecraft.world.level.block.state.BlockState getOriginalState() {
         return this.originalState;
      }
      public net.minecraft.world.level.block.state.BlockState getState() {
         return (net.minecraft.world.level.block.state.BlockState)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.block.state.BlockState.class, this, CropGrowEvent.Post.class, "net/neoforged/neoforge/event/level/block/CropGrowEvent$Post", "getState");
      }
   }

   public static class Pre extends net.neoforged.neoforge.event.level.block.CropGrowEvent {
      private net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result result;
      public Pre(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
         super((net.minecraft.world.level.Level)null, (net.minecraft.core.BlockPos)null, (net.minecraft.world.level.block.state.BlockState)null);
      }
      public void setResult(net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result p0) {
         this.result = p0;
      }
      public net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result getResult() {
         return this.result;
      }

      public enum Result {
         GROW, DEFAULT, DO_NOT_GROW;
         private Result() {
         }
      }
   }
}
