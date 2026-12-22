package dev.neobridge.mixin.ext;

import dev.neobridge.capability.ForgeCaps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O mesmo que o {@link ForgeCapSaveMixin} faz aos BlockEntity, mas para as entidades: guarda debaixo de "ForgeCaps" o
 * que um mod pendurou nelas pelo AttachCapabilitiesEvent. Sem isto a mochila de uma entidade voltava vazia sempre que
 * o chunk era descarregado.
 */
@Mixin(Entity.class)
public abstract class ForgeCapSaveEntityMixin {
   @Inject(method = "saveWithoutId", at = @At("RETURN"))
   private void neobridge$saveForgeCaps(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
      Entity self = (Entity)(Object)this;
      if (self.level() == null) {
         return;
      }

      CompoundTag caps = ForgeCaps.save(this, self.level().registryAccess());
      if (caps != null) {
         tag.put("ForgeCaps", caps);
      }
   }

   @Inject(method = "load", at = @At("TAIL"))
   private void neobridge$loadForgeCaps(CompoundTag tag, CallbackInfo ci) {
      Entity self = (Entity)(Object)this;
      if (self.level() != null && tag.contains("ForgeCaps", 10)) {
         ForgeCaps.loadLater(this, tag.getCompound("ForgeCaps"), self.level().registryAccess());
      }
   }
}
