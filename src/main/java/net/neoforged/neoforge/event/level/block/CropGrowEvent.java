package net.neoforged.neoforge.event.level.block;

public abstract class CropGrowEvent extends net.neoforged.neoforge.event.level.BlockEvent {
   public CropGrowEvent(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
      super(p0, p1, p2);
   }

   public static class Post extends net.neoforged.neoforge.event.level.block.CropGrowEvent {
      private net.minecraft.world.level.block.state.BlockState originalState;
      public Post(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.block.state.BlockState p3) {
         super(p0, p1, p3);
         this.originalState = p2;
      }
      public net.minecraft.world.level.block.state.BlockState getOriginalState() {
         return this.originalState;
      }
      public net.minecraft.world.level.block.state.BlockState getState() {
         return super.getState();
      }
   }

   public static class Pre extends net.neoforged.neoforge.event.level.block.CropGrowEvent {
      private net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result result = net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result.DEFAULT;
      public Pre(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
         super(p0, p1, p2);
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
