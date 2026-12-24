package net.neoforged.neoforge.common.conditions;

public class ConditionContext implements net.neoforged.neoforge.common.conditions.ICondition.IContext {
   private net.minecraft.tags.TagManager tagManager;
   private java.util.Map<net.minecraft.resources.ResourceKey<?>, java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Collection<net.minecraft.core.Holder<?>>>> loadedTags;
   public ConditionContext(net.minecraft.tags.TagManager p0) {
      this.tagManager = p0;
   }
   public <T> java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Collection<net.minecraft.core.Holder<T>>> getAllTags(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0) {
      return (java.util.Map<net.minecraft.resources.ResourceLocation, java.util.Collection<net.minecraft.core.Holder<T>>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, ConditionContext.class, "net/neoforged/neoforge/common/conditions/ConditionContext", "getAllTags");
   }
}
