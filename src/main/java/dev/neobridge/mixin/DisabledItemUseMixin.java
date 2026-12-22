package dev.neobridge.mixin;

import dev.neobridge.NeoModManager;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Itens de um mod NeoForge desativado nao se usam nem se pousam. Os blocos e itens dele ficam registados, mas o codigo
 * por tras falta (o Better Pipes sem o ARLib: pousar um tubo criava um BlockEntity cuja classe nao carrega e o jogo
 * crashava). Em vez disso o jogador ve na barra de acao porque.
 */
@Mixin(ItemStack.class)
abstract class DisabledItemUseMixin {
   @Shadow
   public abstract Item getItem();

   @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
   private void neobridge$disabledUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
      if (NeoModManager.anyDisabled() && NeoModManager.refuseDisabledItem(this.getItem(), context.getPlayer())) {
         cir.setReturnValue(InteractionResult.FAIL);
      }
   }

   @Inject(method = "use", at = @At("HEAD"), cancellable = true)
   private void neobridge$disabledUse(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
      if (NeoModManager.anyDisabled() && NeoModManager.refuseDisabledItem(this.getItem(), player)) {
         cir.setReturnValue(InteractionResultHolder.fail((ItemStack)(Object)this));
      }
   }
}
