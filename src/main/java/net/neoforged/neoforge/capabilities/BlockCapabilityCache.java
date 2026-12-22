package net.neoforged.neoforge.capabilities;

import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

// Sem cache real: o NeoBridge nao rastreia invalidacoes, entao cada consulta resolve a capability de novo.
public final class BlockCapabilityCache<T, C> {
   private final BlockCapability<T, C> capability;
   private final ServerLevel level;
   private final BlockPos pos;
   private final C context;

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
      return new BlockCapabilityCache<>(capability, level, pos, context);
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
