package dev.neobridge.mixin.event;

import dev.neobridge.bridge.WorldModifiers;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ver WorldModifiers. */
public final class WorldModifierMixins {
   private WorldModifierMixins() {
   }
   /** Mesmo ponto em que a Fabric API aplica as modificacoes de biomas dela, e depois dela. */
   @Mixin(value = MinecraftServer.class, priority = 1100)
   public abstract static class Worlds {
      @Shadow
      public abstract RegistryAccess.Frozen registryAccess();

      @Inject(method = "<init>", at = @At("RETURN"))
      private void neobridge$worldModifiers(CallbackInfo ci) {
         // os modificadores dos mods perguntam pelo servidor em curso (o Puzzles Lib); o NeoForge ja o tem nesta altura
         net.neoforged.neoforge.server.ServerLifecycleHooks.neobridge$setServer((MinecraftServer)(Object)this);
         WorldModifiers.apply(this.registryAccess());
      }
   }
}
