package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.event.BridgeEventBus;
import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Duas coisas no mesmo sitio, o unico por onde passa tudo o que um jogador larga (largar a mao com o Q, e o inventario
 * todo quando ele morre):
 *
 * <p>1) O inventario tem de entrar no LivingDropsEvent, como no Forge. A captura de drops so apanhava o que passa pelo
 * spawnAtLocation da Entity, e isto poe o item no mundo diretamente: um mod que mexesse nos drops da morte (tumulos,
 * mochilas, encantamentos que guardam o item) nao via nada do inventario.
 *
 * <p>2) O ItemTossEvent nunca chegava a disparar. Cancela-lo quer dizer "eu trato disto", como no Forge: o item nao vai
 * para o mundo, fica para o mod fazer dele o que quiser.
 */
@Mixin(ServerPlayer.class)
public abstract class PlayerDropCaptureMixin {
   @WrapOperation(
      method = "drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
   )
   private boolean neobridge$dropping(Level level, Entity entity, Operation<Boolean> original) {
      if (!(entity instanceof ItemEntity item)) {
         return original.call(level, entity);
      }

      Collection<ItemEntity> captured = ((IEntityExtension)this).captureDrops();
      if (captured != null) {
         captured.add(item);
         return true;
      }

      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ItemTossEvent.class) && bus.post(new ItemTossEvent(item, (ServerPlayer)(Object)this)).isCanceled()) {
         return true;
      }

      return original.call(level, entity);
   }
}
