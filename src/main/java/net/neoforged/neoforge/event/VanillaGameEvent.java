package net.neoforged.neoforge.event;

public class VanillaGameEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.level.Level level;
   private net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> vanillaEvent;
   private net.minecraft.world.phys.Vec3 position;
   private net.minecraft.world.level.gameevent.GameEvent.Context context;
   public VanillaGameEvent(net.minecraft.world.level.Level p0, net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> p1, net.minecraft.world.phys.Vec3 p2, net.minecraft.world.level.gameevent.GameEvent.Context p3) {
      this.level = p0;
      this.vanillaEvent = p1;
      this.position = p2;
      this.context = p3;
   }
   public net.minecraft.world.level.Level getLevel() {
      return this.level;
   }
   public net.minecraft.world.entity.Entity getCause() {
      return (net.minecraft.world.entity.Entity)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.Entity.class, this, VanillaGameEvent.class, "net/neoforged/neoforge/event/VanillaGameEvent", "getCause");
   }
   public net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> getVanillaEvent() {
      return this.vanillaEvent;
   }
   public net.minecraft.world.phys.Vec3 getEventPosition() {
      return (net.minecraft.world.phys.Vec3)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.phys.Vec3.class, this, VanillaGameEvent.class, "net/neoforged/neoforge/event/VanillaGameEvent", "getEventPosition");
   }
   public net.minecraft.world.level.gameevent.GameEvent.Context getContext() {
      return this.context;
   }
}
