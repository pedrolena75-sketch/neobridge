package net.neoforged.neoforge.common.damagesource;

public interface IScalingFunction {
   public static final net.neoforged.neoforge.common.damagesource.IScalingFunction DEFAULT = (source, target, amount, difficulty) -> {
      if (!source.scalesWithDifficulty()) {
         return amount;
      }
      return switch (difficulty) {
         case PEACEFUL -> 0.0F;
         case EASY -> Math.min(amount / 2.0F + 1.0F, amount);
         case NORMAL -> amount;
         case HARD -> amount * 1.5F;
      };
   };
   public abstract float scaleDamage(net.minecraft.world.damagesource.DamageSource p0, net.minecraft.world.entity.player.Player p1, float p2, net.minecraft.world.Difficulty p3);
}
