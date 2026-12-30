package dev.neobridge.mixin.client;

import dev.neobridge.client.NeoBridgeClient;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Os recursos acabaram de abrir e ainda ninguem os leu: a primeira vez e o setup do cliente. */
@Mixin(ReloadableResourceManager.class)
abstract class ReloadableResourceManagerMixin {
   @Inject(
      method = "createReload",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/SimpleReloadInstance;create(Lnet/minecraft/server/packs/resources/ResourceManager;Ljava/util/List;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/util/concurrent/CompletableFuture;Z)Lnet/minecraft/server/packs/resources/ReloadInstance;")
   )
   private void neobridge$clientSetup(CallbackInfoReturnable<ReloadInstance> cir) {
      NeoBridgeClient.clientSetup();
   }
}
