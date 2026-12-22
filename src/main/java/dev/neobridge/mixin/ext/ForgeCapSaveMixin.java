package dev.neobridge.mixin.ext;

import dev.neobridge.capability.ForgeCaps;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Guarda no save as capabilities penduradas num BlockEntity pelo AttachCapabilitiesEvent, debaixo de "ForgeCaps", como
 * o Forge faz. Sem isto o que um mod pendurava voltava vazio quando o mundo recarregava.
 */
@Mixin(BlockEntity.class)
public abstract class ForgeCapSaveMixin {
   @Inject(method = "saveAdditional", at = @At("TAIL"))
   private void neobridge$saveForgeCaps(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
      CompoundTag caps = ForgeCaps.save(this, registries);
      if (caps != null) {
         tag.put("ForgeCaps", caps);
      }
   }

   @Inject(method = "loadAdditional", at = @At("TAIL"))
   private void neobridge$loadForgeCaps(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
      if (tag.contains("ForgeCaps", 10)) {
         ForgeCaps.loadLater(this, tag.getCompound("ForgeCaps"), registries);
      }
   }
}
