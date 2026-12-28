package net.neoforged.neoforge.common.damagesource;

public interface IDeathMessageProvider {
   public static final net.neoforged.neoforge.common.damagesource.IDeathMessageProvider DEFAULT = (entity, lastEntry, mostSignificantFall) -> lastEntry.source().getLocalizedDeathMessage(entity);
   public abstract net.minecraft.network.chat.Component getDeathMessage(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.damagesource.CombatEntry p1, net.minecraft.world.damagesource.CombatEntry p2);
}
