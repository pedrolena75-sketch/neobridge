package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O ItemExpireEvent existia mas nunca disparava: e por aqui que um mod deixa um item ficar no chao mais tempo, ou
 * para sempre. O discard apanhado e o segundo do tick (ordinal 1), que e o dos 6000 ticks de vida; o primeiro e o
 * do item vazio e nao tem nada que ver com isto.
 */
@Mixin(ItemEntity.class)
public abstract class ItemExpireMixin {
   @Shadow
   private int age;

   @WrapOperation(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V", ordinal = 1)
   )
   private void neobridge$expire(ItemEntity item, Operation<Void> original) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!bus.hasListeners(ItemExpireEvent.class)) {
         original.call(item);
         return;
      }

      ItemExpireEvent event = bus.post(new ItemExpireEvent(item));
      if (event.isCanceled()) {
         // o mod ficou com ele: comeca a contar de novo
         this.age = 0;
      } else if (event.getExtraLife() > 0) {
         this.age -= event.getExtraLife();
      } else {
         original.call(item);
      }
   }
}
