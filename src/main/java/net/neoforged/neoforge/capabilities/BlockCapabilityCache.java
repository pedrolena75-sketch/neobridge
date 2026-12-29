package net.neoforged.neoforge.capabilities;

import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.extensions.ILevelExtension;

// Sem cache real: cada consulta resolve a capability de novo. Os avisos de mudanca chegam a quem os pediu.
public final class BlockCapabilityCache<T, C> {
   private final BlockCapability<T, C> capability;
   private final ServerLevel level;
   private final BlockPos pos;
   private final C context;
   // o mundo so guarda uma referencia fraca: e isto que o mantem vivo enquanto o cache viver
   private ICapabilityInvalidationListener listener;

   private BlockCapabilityCache(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
      this.capability = capability;
      this.level = level;
      this.pos = pos.immutable();
      this.context = context;
   }

   public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
      return new BlockCapabilityCache<>(capability, level, pos, context);
   }

   public static <T, C> BlockCapabilityCache<T, C> create(
      BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context, BooleanSupplier isValid, Runnable invalidationListener
   ) {
      BlockCapabilityCache<T, C> cache = new BlockCapabilityCache<>(capability, level, pos, context);
      cache.listener = () -> {
         if (!isValid.getAsBoolean()) {
            return false;
         }

         invalidationListener.run();
         return true;
      };
      ((ILevelExtension)level).registerCapabilityListener(cache.pos, cache.listener);
      return cache;
   }

   public ServerLevel level() {
      return this.level;
   }

   public BlockPos pos() {
      return this.pos;
   }

   public C context() {
      return this.context;
   }

   public T getCapability() {
      return this.level.isLoaded(this.pos) ? this.capability.getCapability(this.level, this.pos, null, null, this.context) : null;
   }
}
