package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
public abstract class FovMixin {
   /** O patch do NeoForge troca este lerp final pelo evento, que recebe o valor em bruto e a escala das opcoes. */
   @WrapOperation(method = "getFieldOfViewModifier", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"))
   private float neobridge$fov(float fovScale, float start, float modifier, Operation<Float> original) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      return bus.hasListeners(ComputeFovModifierEvent.class)
         ? bus.post(new ComputeFovModifierEvent((AbstractClientPlayer)(Object)this, modifier, fovScale)).getNewFovModifier()
         : original.call(fovScale, start, modifier);
   }
}
