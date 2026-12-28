package net.neoforged.neoforge.event.entity.living;

public class MobSplitEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   protected net.minecraft.world.entity.Mob parent;
   protected java.util.List<net.minecraft.world.entity.Mob> children;
   public MobSplitEvent(net.minecraft.world.entity.Mob p0, java.util.List<net.minecraft.world.entity.Mob> p1) {
      this.parent = p0;
      this.children = p1;
   }
   public net.minecraft.world.entity.Mob getParent() {
      return this.parent;
   }
   public java.util.List<net.minecraft.world.entity.Mob> getChildren() {
      return this.children;
   }
   public void setCanceled(boolean p0) {
      net.neoforged.bus.api.ICancellableEvent.super.setCanceled(p0);
   }
}
