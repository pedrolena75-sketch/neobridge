package net.neoforged.neoforge.event.level;

public class ModifyCustomSpawnersEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.server.level.ServerLevel serverLevel;
   private java.util.List<net.minecraft.world.level.CustomSpawner> customSpawners;
   public ModifyCustomSpawnersEvent(net.minecraft.server.level.ServerLevel p0, java.util.List<net.minecraft.world.level.CustomSpawner> p1) {
      this.serverLevel = p0;
      this.customSpawners = p1;
   }
   public net.minecraft.server.level.ServerLevel getLevel() {
      return (net.minecraft.server.level.ServerLevel)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.level.ServerLevel.class, this, ModifyCustomSpawnersEvent.class, "net/neoforged/neoforge/event/level/ModifyCustomSpawnersEvent", "getLevel");
   }
   public java.util.List<net.minecraft.world.level.CustomSpawner> getCustomSpawners() {
      return this.customSpawners;
   }
   public void addCustomSpawner(net.minecraft.world.level.CustomSpawner p0) {
   }
}
