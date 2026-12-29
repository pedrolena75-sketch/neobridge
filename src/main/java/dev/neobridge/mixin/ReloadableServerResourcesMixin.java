package dev.neobridge.mixin;

import dev.neobridge.bridge.GameEventBridge;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.flag.FeatureFlagSet;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Apanha o contexto do reload de datapacks, para o AddReloadListenerEvent o poder entregar.
 *
 * <p>No NeoForge esse evento e disparado de dentro do construtor do ReloadableServerResources, e por isso traz os
 * recursos e os registos. Aqui e disparado por um listener de reload da Fabric, que nao recebe nada: sem isto os dois
 * iam a null, e um mod que fizesse getRegistryAccess() ou getServerResources() levava NPE e deitava abaixo o reload de
 * datapacks (e com ele a abertura do mundo).
 *
 * <p>Os registos apanham-se a entrada e os recursos mal sao criados: os dois antes de qualquer listener correr.
 */
@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin {
   @Inject(method = "loadResources", at = @At("HEAD"))
   private static void neobridge$captureRegistries(
      ResourceManager manager,
      LayeredRegistryAccess<RegistryLayer> registries,
      FeatureFlagSet features,
      Commands.CommandSelection selection,
      int functionCompilationLevel,
      Executor background,
      Executor main,
      CallbackInfoReturnable<CompletableFuture<ReloadableServerResources>> cir
   ) {
      GameEventBridge.neobridge$reloadRegistries(registries == null ? null : registries.compositeAccess());
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void neobridge$captureResources(CallbackInfo ci) {
      GameEventBridge.neobridge$reloadResources((ReloadableServerResources)(Object)this);
   }

   public ICondition.IContext getConditionContext() {
      return GameEventBridge.conditionContext();
   }
}
