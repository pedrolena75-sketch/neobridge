package dev.neobridge.mixin;

import dev.neobridge.bridge.GameEventBridge;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.flag.FeatureFlagSet;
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
 * <p>Os registos apanham-se a entrada, que e antes de qualquer listener correr. Os recursos so existem quando o reload
 * acaba, por isso penduram-se no futuro que o metodo devolve.
 *
 * <p>shortcut: no primeiro reload de todos, os recursos ainda chegam a null a quem pergunte a meio desse mesmo reload
 * (os registos nao). Para os ter logo era preciso disparar o evento de dentro do vanilla, como o NeoForge faz.
 */
@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin implements dev.neobridge.compat.ReloadContextExt {
   @org.spongepowered.asm.mixin.Unique
   private net.neoforged.neoforge.common.conditions.ICondition.IContext neobridge$conditions = net.neoforged.neoforge.common.conditions.ICondition.IContext.EMPTY;
   @org.spongepowered.asm.mixin.Unique
   private net.minecraft.core.HolderLookup.Provider neobridge$registries;

   @Override
   public net.neoforged.neoforge.common.conditions.ICondition.IContext getConditionContext() {
      return this.neobridge$conditions;
   }

   @Override
   public net.minecraft.core.HolderLookup.Provider getRegistryLookup() {
      return this.neobridge$registries;
   }

   @com.llamalad7.mixinextras.injector.ModifyReturnValue(method = "listeners", at = @At("RETURN"))
   private java.util.List<net.minecraft.server.packs.resources.PreparableReloadListener> neobridge$giveContext(
      java.util.List<net.minecraft.server.packs.resources.PreparableReloadListener> listeners
   ) {
      GameEventBridge.giveContext(listeners, this);
      return listeners;
   }

   @Inject(method = "loadResources", at = @At("HEAD"))
   private static void neobridge$captureRegistries(
      ResourceManager manager,
      LayeredRegistryAccess<RegistryLayer> registries,
      List<Registry.PendingTags<?>> pendingTags,
      FeatureFlagSet features,
      Commands.CommandSelection selection,
      int functionCompilationLevel,
      Executor background,
      Executor main,
      CallbackInfoReturnable<CompletableFuture<ReloadableServerResources>> cir
   ) {
      GameEventBridge.neobridge$reloadRegistries(registries == null ? null : registries.compositeAccess());
      GameEventBridge.reloadConditions = registries == null
         ? net.neoforged.neoforge.common.conditions.ICondition.IContext.EMPTY
         : new net.neoforged.neoforge.common.conditions.ConditionContext(pendingTags, registries.compositeAccess(), features);
   }

   /** Ja aqui, e nao no fim do carregamento: os ouvintes dos mods correm a meio e precisam destes, nao dos do anterior. */
   @Inject(method = "<init>", at = @At("RETURN"))
   private void neobridge$captureResources(
      LayeredRegistryAccess<RegistryLayer> layers,
      net.minecraft.core.HolderLookup.Provider registries,
      FeatureFlagSet features,
      Commands.CommandSelection selection,
      List<Registry.PendingTags<?>> pendingTags,
      int functionCompilationLevel,
      CallbackInfo ci
   ) {
      this.neobridge$registries = registries;
      this.neobridge$conditions = GameEventBridge.reloadConditions;
      GameEventBridge.neobridge$reloadResources((ReloadableServerResources)(Object)this);
   }
}
