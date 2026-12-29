package dev.neobridge.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.attachment.NeoForgeWorldData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Depois do Fabric (prioridade 1000), que no fim do mesmo construtor prepara os dados do mundo. */
@Mixin(value = ServerLevel.class, priority = 1500)
public abstract class LevelAttachmentReadMixin {
   @Inject(method = "<init>", at = @At("TAIL"))
   private void neobridge$fromNeoForge(CallbackInfo ci, @Local(argsOnly = true) LevelStorageSource.LevelStorageAccess storage) {
      ServerLevel self = (ServerLevel)(Object)this;
      NeoForgeWorldData.readLevel(self, storage.getDimensionPath(self.dimension()));
   }
}
