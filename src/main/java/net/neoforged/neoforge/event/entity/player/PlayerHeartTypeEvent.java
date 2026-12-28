package net.neoforged.neoforge.event.entity.player;

public class PlayerHeartTypeEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.client.gui.Gui.HeartType originalType;
   private net.minecraft.client.gui.Gui.HeartType type;
   public PlayerHeartTypeEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.client.gui.Gui.HeartType p1) {
      super(p0);
      this.originalType = p1;
      this.type = p1;
   }
   public net.minecraft.client.gui.Gui.HeartType getOriginalType() {
      return this.originalType;
   }
   public net.minecraft.client.gui.Gui.HeartType getType() {
      return this.type;
   }
   public void setType(net.minecraft.client.gui.Gui.HeartType p0) {
      this.type = p0;
   }
}
