package net.neoforged.neoforge.resource;

public abstract class ContextAwareReloadListener implements net.minecraft.server.packs.resources.PreparableReloadListener {
   private net.neoforged.neoforge.common.conditions.ICondition.IContext conditionContext;
   private net.minecraft.core.HolderLookup.Provider registryLookup;
   public ContextAwareReloadListener() {
   }
   public void injectContext(net.neoforged.neoforge.common.conditions.ICondition.IContext p0, net.minecraft.core.HolderLookup.Provider p1) {
   }
   protected final net.neoforged.neoforge.common.conditions.ICondition.IContext getContext() {
      return (net.neoforged.neoforge.common.conditions.ICondition.IContext)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.conditions.ICondition.IContext.class, this, ContextAwareReloadListener.class, "net/neoforged/neoforge/resource/ContextAwareReloadListener", "getContext");
   }
   protected final net.minecraft.core.HolderLookup.Provider getRegistryLookup() {
      return this.registryLookup;
   }
   protected final net.neoforged.neoforge.common.conditions.ConditionalOps<com.google.gson.JsonElement> makeConditionalOps() {
      return (net.neoforged.neoforge.common.conditions.ConditionalOps<com.google.gson.JsonElement>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.conditions.ConditionalOps.class, this, ContextAwareReloadListener.class, "net/neoforged/neoforge/resource/ContextAwareReloadListener", "makeConditionalOps");
   }
}
