package net.neoforged.neoforge.common.damagesource;

public interface IScalingFunction {
   public static final net.neoforged.neoforge.common.damagesource.IScalingFunction DEFAULT = null;
   public abstract float scaleDamage(net.minecraft.world.damagesource.DamageSource p0, net.minecraft.world.entity.player.Player p1, float p2, net.minecraft.world.Difficulty p3);
}
