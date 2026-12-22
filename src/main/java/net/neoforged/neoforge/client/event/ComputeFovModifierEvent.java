package net.neoforged.neoforge.client.event;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;

public class ComputeFovModifierEvent extends Event {
   private final Player player;
   private final float fovModifier;
   private float newFovModifier;

   public ComputeFovModifierEvent(Player player, float fovModifier) {
      this.player = player;
      this.fovModifier = fovModifier;
      this.newFovModifier = fovModifier;
   }

   public Player getPlayer() {
      return this.player;
   }

   public float getFovModifier() {
      return this.fovModifier;
   }

   public float getNewFovModifier() {
      return this.newFovModifier;
   }

   public void setNewFovModifier(float newFovModifier) {
      this.newFovModifier = newFovModifier;
   }
}
