package net.neoforged.neoforge.common.extensions;

public interface IMobEffectExtension {
   public default void fillEffectCures(java.util.Set<net.neoforged.neoforge.common.EffectCure> p0, net.minecraft.world.effect.MobEffectInstance p1) {
   }
   public default int getSortOrder(net.minecraft.world.effect.MobEffectInstance p0) {
      return 0;
   }
}
