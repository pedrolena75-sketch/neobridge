package net.neoforged.neoforge.resource;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.neobridge.bridge.GameEventBridge;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;

public abstract class ContextAwareReloadListener implements PreparableReloadListener {
   private ICondition.IContext conditionContext;
   private HolderLookup.Provider registryLookup;

   public void injectContext(ICondition.IContext context, HolderLookup.Provider registryLookup) {
      this.conditionContext = context;
      this.registryLookup = registryLookup;
   }

   /** O contexto dado por fora ou, se ninguem o deu, o do datapack que se esta a carregar. */
   protected final ICondition.IContext getContext() {
      return this.conditionContext != null ? this.conditionContext : GameEventBridge.conditionContext();
   }

   protected final HolderLookup.Provider getRegistryLookup() {
      if (this.registryLookup != null) {
         return this.registryLookup;
      }

      HolderLookup.Provider current = GameEventBridge.reloadRegistries();
      return current != null ? current : RegistryAccess.EMPTY;
   }

   protected final ConditionalOps<JsonElement> makeConditionalOps() {
      return new ConditionalOps<>(this.getRegistryLookup().createSerializationContext(JsonOps.INSTANCE), this.getContext());
   }
}
