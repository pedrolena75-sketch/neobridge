package net.neoforged.neoforge.common.conditions;

public class ItemExistsCondition implements net.neoforged.neoforge.common.conditions.ICondition {
   public static com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.conditions.ItemExistsCondition> CODEC;
   private net.minecraft.resources.ResourceLocation item;
   public ItemExistsCondition(java.lang.String p0) {
      this.item = null;
   }
   public ItemExistsCondition(java.lang.String p0, java.lang.String p1) {
      this.item = null;
   }
   public ItemExistsCondition(net.minecraft.resources.ResourceLocation p0) {
      this.item = p0;
   }
   public boolean test(net.neoforged.neoforge.common.conditions.ICondition.IContext p0) {
      return false;
   }
   public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition> codec() {
      return null;
   }
   public net.minecraft.resources.ResourceLocation getItem() {
      return this.item;
   }
   public java.lang.String toString() {
      return null;
   }
}
