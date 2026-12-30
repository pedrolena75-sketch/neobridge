package dev.neobridge.mixin.client;

import dev.neobridge.ext.HiddenPack;
import java.util.List;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PackSelectionModel.class)
public abstract class PackSelectionModelMixin {
   @Shadow
   @Final
   List<Pack> selected;
   @Shadow
   @Final
   List<Pack> unselected;

   @Inject(method = {"<init>", "findNewPacks"}, at = @At("TAIL"))
   private void neobridge$withoutHidden(CallbackInfo ci) {
      this.selected.removeIf(pack -> ((HiddenPack)pack).neobridge$hidden());
      this.unselected.removeIf(pack -> ((HiddenPack)pack).neobridge$hidden());
   }
}
