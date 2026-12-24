package net.neoforged.neoforge.entity;

public class XpOrbTargetingEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.world.entity.ExperienceOrb xpOrb;
   private double scanDistance;
   private java.util.Optional<net.minecraft.world.entity.player.Player> followingPlayer;
   public XpOrbTargetingEvent(net.minecraft.world.entity.ExperienceOrb p0, double p1) {
      this.xpOrb = p0;
      this.scanDistance = p1;
   }
   public net.minecraft.world.entity.player.Player getFollowingPlayer() {
      return (net.minecraft.world.entity.player.Player)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.player.Player.class, this, XpOrbTargetingEvent.class, "net/neoforged/neoforge/entity/XpOrbTargetingEvent", "getFollowingPlayer");
   }
   public void setFollowingPlayer(net.minecraft.world.entity.player.Player p0) {
   }
   public net.minecraft.world.entity.ExperienceOrb getXpOrb() {
      return this.xpOrb;
   }
   public double getScanDistance() {
      return this.scanDistance;
   }
}
