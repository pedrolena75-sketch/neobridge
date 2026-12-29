package dev.neobridge.mixin.ext;

import dev.neobridge.runtime.TickTimes;
import java.util.function.BooleanSupplier;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.Util;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Mede cada mundo em separado. */
public final class TickTimeMixins {
   private TickTimeMixins() {
   }
   @Mixin(MinecraftServer.class)
   public abstract static class Times {
      @Shadow
      private int tickCount;

      @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V"))
      private void neobridge$time(ServerLevel level, BooleanSupplier hasTime, Operation<Void> original) {
         long start = Util.getNanos();
         original.call(level, hasTime);
         TickTimes.record(level.dimension(), this.tickCount, Util.getNanos() - start);
      }

      public long[] getTickTime(ResourceKey<Level> dimension) {
         return TickTimes.of(dimension);
      }
   }
}
