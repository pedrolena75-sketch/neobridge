package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O BonemealEvent nunca disparava, e e dele que dependem os mods de agricultura para o po de osso fazer crescer o que
 * eles acrescentaram. Cancelar quer dizer "ja tratei disto": o resultado vem do proprio evento, como no Forge.
 *
 * <p>shortcut: e no useOn, que e por onde o jogador usa o po de osso (e onde o NeoForge tambem dispara o evento). O po
 * de osso largado por um dispenser vai por outro caminho e nao dispara o evento; falta cobrir esse se algum mod precisar.
 */
@Mixin(BoneMealItem.class)
public abstract class BonemealMixin {
   @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
   private void neobridge$bonemeal(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!bus.hasListeners(BonemealEvent.class)) {
         return;
      }

      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      BonemealEvent event = bus.post(new BonemealEvent(context.getPlayer(), level, pos, level.getBlockState(pos), context.getItemInHand()));
      if (event.neobridge$result == net.neoforged.bus.api.Event.Result.ALLOW) {
         // no Forge quem trata do assunto responde ALLOW, e e o jogo que gasta o po de osso
         context.getItemInHand().shrink(1);
         cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
      } else if (event.isCanceled()) {
         cir.setReturnValue(event.isSuccessful() ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.FAIL);
      }
   }
}
