package net.neoforged.neoforge.common.advancements.critereon;

public final class ItemAbilityPredicate implements net.minecraft.advancements.critereon.ItemSubPredicate {
   private net.neoforged.neoforge.common.ItemAbility action;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate> CODEC = net.neoforged.neoforge.common.ItemAbility.CODEC.xmap(net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate::new, net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate::action);
   public static final net.minecraft.advancements.critereon.ItemSubPredicate.Type<net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate> TYPE = new net.minecraft.advancements.critereon.ItemSubPredicate.Type<>(CODEC);
   public ItemAbilityPredicate(net.neoforged.neoforge.common.ItemAbility p0) {
      this.action = p0;
   }
   public boolean matches(net.minecraft.world.item.ItemStack p0) {
      return ((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)p0).canPerformAction(this.action);
   }
   public final java.lang.String toString() {
      return "ItemAbilityPredicate[action=" + this.action + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.action);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ItemAbilityPredicate other && java.util.Objects.equals(this.action, other.action);
   }
   public net.neoforged.neoforge.common.ItemAbility action() {
      return this.action;
   }
}
