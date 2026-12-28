package net.neoforged.neoforge.event.entity.living;

public class SpawnClusterSizeEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent {
   private int size;
   public SpawnClusterSizeEvent(net.minecraft.world.entity.Mob p0) {
      super(p0);
      this.size = p0.getMaxSpawnClusterSize();
   }
   public int getSize() {
      return this.size;
   }
   public void setSize(int p0) {
      this.size = p0;
   }
   public net.minecraft.world.entity.Mob getEntity() {
      return (net.minecraft.world.entity.Mob)super.getEntity();
   }
}
