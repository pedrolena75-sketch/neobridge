package dev.neobridge.mixin.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** PlayerContainerEvent.Open / Close nos mesmos pontos que o NeoForge (o Brandon's Core segue assim os menus abertos). */
@Mixin(ServerPlayer.class)
abstract class PlayerContainerEventsMixin {
   @Inject(
      method = "openMenu",
      at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ServerPlayer;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
   )
   private void neobridge$opened(MenuProvider provider, CallbackInfoReturnable<java.util.OptionalInt> cir) {
      ServerPlayer self = (ServerPlayer)(Object)this;
      NeoForge.EVENT_BUS.post(new PlayerContainerEvent.Open(self, self.containerMenu));
   }

   /** Menus que pedem para o cliente nao fechar o anterior: o rato fica onde estava. */
   @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(
      method = "openMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;closeContainer()V"), require = 0
   )
   private void neobridge$keepScreen(
      ServerPlayer self, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) MenuProvider provider
   ) {
      if (dev.neobridge.compat.Overrides.has(provider, "shouldTriggerClientSideContainerClosingOnOpen")
         && !((net.neoforged.neoforge.client.extensions.IMenuProviderExtension)provider).shouldTriggerClientSideContainerClosingOnOpen()) {
         self.doCloseContainer();
      } else {
         original.call(self);
      }
   }

   /** Dados extra do menu, mesmo antes do pacote que o abre no cliente. */
   @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(
      method = "openMenu",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/MenuProvider;createMenu(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/inventory/AbstractContainerMenu;")
   )
   private net.minecraft.world.inventory.AbstractContainerMenu neobridge$menuData(
      MenuProvider provider, int id, net.minecraft.world.entity.player.Inventory inventory, Player player,
      com.llamalad7.mixinextras.injector.wrapoperation.Operation<net.minecraft.world.inventory.AbstractContainerMenu> original
   ) {
      net.minecraft.world.inventory.AbstractContainerMenu menu = original.call(provider, id, inventory, player);
      if (menu != null) {
         dev.neobridge.ext.MenuBridge.sendData((ServerPlayer)player, provider, menu);
      }

      return menu;
   }

   @Inject(method = "openHorseInventory", at = @At("TAIL"))
   private void neobridge$openedHorse(AbstractHorse horse, Container container, CallbackInfo ci) {
      ServerPlayer self = (ServerPlayer)(Object)this;
      NeoForge.EVENT_BUS.post(new PlayerContainerEvent.Open(self, self.containerMenu));
   }

   @Inject(method = "doCloseContainer", at = @At("HEAD"))
   private void neobridge$closing(CallbackInfo ci) {
      Player self = (ServerPlayer)(Object)this;
      NeoForge.EVENT_BUS.post(new PlayerContainerEvent.Close(self, self.containerMenu));
   }
}
