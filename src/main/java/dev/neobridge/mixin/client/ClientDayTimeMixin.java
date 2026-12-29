package dev.neobridge.mixin.client;

import dev.neobridge.ext.DayTimeSpeed;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientLevel.class)
public abstract class ClientDayTimeMixin {
   @ModifyArg(method = "tickTime", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel$ClientLevelData;setDayTime(J)V"))
   private long neobridge$advance(long next) {
      return next - 1L + DayTimeSpeed.of((Level)(Object)this).advance();
   }
}
