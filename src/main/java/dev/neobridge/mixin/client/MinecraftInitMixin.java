package dev.neobridge.mixin.client;

import dev.neobridge.client.NeoBridgeClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O ponto do construtor em que o NeoForge chama ClientHooks.initClientHooks: o Gui ja existe, os recursos ainda nao carregaram. */
@Mixin(Minecraft.class)
abstract class MinecraftInitMixin {
   @Inject(
      method = "<init>",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;gui:Lnet/minecraft/client/gui/Gui;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
   )
   private void neobridge$initClientHooks(GameConfig config, CallbackInfo ci) {
      NeoBridgeClient.initClientHooks();
   }
}
