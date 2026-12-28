package net.neoforged.neoforge.event.level;

public class AlterGroundEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context ctx;
   private java.util.List<net.minecraft.core.BlockPos> positions;
   private net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider provider;
   public AlterGroundEvent(net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context p0, java.util.List<net.minecraft.core.BlockPos> p1, net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider p2) {
      this.ctx = p0;
      this.positions = new java.util.ArrayList<>(p1);
      this.provider = p2;
   }
   public net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context getContext() {
      return this.ctx;
   }
   public java.util.List<net.minecraft.core.BlockPos> getPositions() {
      return this.positions;
   }
   public net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider getStateProvider() {
      return this.provider;
   }
   public void setStateProvider(net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider p0) {
      this.provider = p0;
   }

   public interface StateProvider {
      public abstract net.minecraft.world.level.block.state.BlockState getState(net.minecraft.util.RandomSource p0, net.minecraft.core.BlockPos p1);
   }
}
