package dev.neobridge.mixin.ext;

import dev.neobridge.capability.CapabilityListeners;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Os avisos de capability so existem no servidor, como no NeoForge. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelCapabilityMixin implements ILevelExtension {
   @Unique
   private final CapabilityListeners neobridge$capabilityListeners = new CapabilityListeners();

   @Override
   public void invalidateCapabilities(BlockPos pos) {
      this.neobridge$capabilityListeners.invalidate(pos);
   }

   @Override
   public void invalidateCapabilities(ChunkPos pos) {
      this.neobridge$capabilityListeners.invalidate(pos);
   }

   @Override
   public void registerCapabilityListener(BlockPos pos, ICapabilityInvalidationListener listener) {
      this.neobridge$capabilityListeners.add(pos, listener);
   }
}
