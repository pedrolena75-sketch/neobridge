package net.neoforged.neoforge.event.level;

public class AlterGroundEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context ctx;
   private java.util.List<net.minecraft.core.BlockPos> positions;
   private net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider provider;
   public AlterGroundEvent(net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context p0, java.util.List<net.minecraft.core.BlockPos> p1, net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider p2) {
      this.ctx = p0;
      this.positions = p1;
   }
   public net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context getContext() {
      return (net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator.Context.class, this, AlterGroundEvent.class, "net/neoforged/neoforge/event/level/AlterGroundEvent", "getContext");
   }
   public java.util.List<net.minecraft.core.BlockPos> getPositions() {
      return this.positions;
   }
   public net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider getStateProvider() {
      return (net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider.class, this, AlterGroundEvent.class, "net/neoforged/neoforge/event/level/AlterGroundEvent", "getStateProvider");
   }
   public void setStateProvider(net.neoforged.neoforge.event.level.AlterGroundEvent.StateProvider p0) {
   }

   public interface StateProvider {
      public abstract net.minecraft.world.level.block.state.BlockState getState(net.minecraft.util.RandomSource p0, net.minecraft.core.BlockPos p1);
   }
}
