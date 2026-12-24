package net.neoforged.neoforge.event;

public class DifficultyChangeEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.world.Difficulty difficulty;
   private net.minecraft.world.Difficulty oldDifficulty;
   public DifficultyChangeEvent(net.minecraft.world.Difficulty p0, net.minecraft.world.Difficulty p1) {
      this.difficulty = p0;
      this.oldDifficulty = p1;
   }
   public net.minecraft.world.Difficulty getDifficulty() {
      return this.difficulty;
   }
   public net.minecraft.world.Difficulty getOldDifficulty() {
      return this.oldDifficulty;
   }
}
