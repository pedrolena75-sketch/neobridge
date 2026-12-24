package net.neoforged.neoforge.common.advancements.critereon;

public final class ItemAbilityPredicate implements net.minecraft.advancements.critereon.ItemSubPredicate {
   private net.neoforged.neoforge.common.ItemAbility action;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate> CODEC = null;
   public static final net.minecraft.advancements.critereon.ItemSubPredicate.Type<net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate> TYPE = null;
   public ItemAbilityPredicate(net.neoforged.neoforge.common.ItemAbility p0) {
      this.action = p0;
   }
   public boolean matches(net.minecraft.world.item.ItemStack p0) {
      return false;
   }
   public final java.lang.String toString() {
      return null;
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public net.neoforged.neoforge.common.ItemAbility action() {
      return null;
   }
}
