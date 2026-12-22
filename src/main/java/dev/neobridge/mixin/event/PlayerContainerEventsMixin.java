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
