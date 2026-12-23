package dev.neobridge.mixin;

import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Um mod desativado a meio do registo deixa para tras objetos que ja pediram o holder intrusivo mas nunca chegaram a
 * ser registados, e o freeze do registo rebenta por causa deles ("Some intrusive holders were not registered"), levando
 * o jogo todo atras por causa de um mod que ja estava desligado. Aqui deitam-se fora, e so quando ha mesmo um mod
 * desativado: sem isso, o rebentar continua a ser o certo, porque e um erro de programacao do mod.
 */
@Mixin(MappedRegistry.class)
public abstract class IntrusiveHolderMixin<T> {
   @Shadow
   private Map<T, Holder.Reference<T>> unregisteredIntrusiveHolders;

   @Inject(method = "freeze", at = @At("HEAD"))
   private void neobridge$dropOrphanHolders(CallbackInfoReturnable<Registry<T>> cir) {
      Map<T, Holder.Reference<T>> orphans = this.unregisteredIntrusiveHolders;
      if (orphans == null || orphans.isEmpty() || !NeoModManager.anyDisabled()) {
         return;
      }

      NeoBridge.LOG.warn(
         "{} objeto(s) ficaram por registar em {}: um mod foi desativado a meio do registo. Deito-os fora para o jogo poder continuar.",
         orphans.size(),
         ((Registry<T>)this).key().location()
      );
      orphans.clear();
   }
}
