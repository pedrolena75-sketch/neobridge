package dev.neobridge.compat;

import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.common.conditions.ICondition;

/** O que o NeoForge junta ao ReloadableServerResources. */
public interface ReloadContextExt {
   ICondition.IContext getConditionContext();

   HolderLookup.Provider getRegistryLookup();
}
