package net.neoforged.neoforge.common.damagesource;

import net.minecraft.world.damagesource.DamageSource;

public class DamageContainer {
   private final DamageSource source;
   private final float originalDamage;
   private float newDamage;
   private int invulnerabilityTicks = 20;

   public DamageContainer(DamageSource source, float originalDamage) {
      this.source = source;
      this.originalDamage = originalDamage;
      this.newDamage = originalDamage;
   }

   public float getOriginalDamage() {
      return this.originalDamage;
   }

   public DamageSource getSource() {
      return this.source;
   }

   public void setNewDamage(float damage) {
      this.newDamage = damage;
   }

   public float getNewDamage() {
      return this.newDamage;
   }

   public float getBlockedDamage() {
      return 0.0F;
   }

   public float getShieldDamage() {
      return 0.0F;
   }

   public void setPostAttackInvulnerabilityTicks(int ticks) {
      this.invulnerabilityTicks = ticks;
   }

   public int getPostAttackInvulnerabilityTicks() {
      return this.invulnerabilityTicks;
   }

   // Reducoes (armadura, encantamentos...) sao calculadas pelo jogo vanilla; os modificadores ficam registrados.
   private final java.util.Map<DamageContainer.Reduction, java.util.List<IReductionFunction>> reductionFunctions = new java.util.EnumMap<>(
      DamageContainer.Reduction.class
   );

   public void addModifier(DamageContainer.Reduction type, IReductionFunction reductionFunction) {
      this.reductionFunctions.computeIfAbsent(type, t -> new java.util.ArrayList<>()).add(reductionFunction);
   }

   public float getReduction(DamageContainer.Reduction type) {
      return 0.0F;
   }

   public enum Reduction {
      INVULNERABILITY,
      ARMOR,
      ENCHANTMENTS,
      MOB_EFFECTS,
      ABSORPTION;
   }
}
