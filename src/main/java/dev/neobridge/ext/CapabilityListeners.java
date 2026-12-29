package dev.neobridge.ext;

import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;

/** O que o NeoForge acrescenta ao ServerLevel para os mods saberem que o vizinho mudou. */
public interface CapabilityListeners {
   void registerCapabilityListener(BlockPos pos, ICapabilityInvalidationListener listener);

   void cleanCapabilityListenerReferences();
}
