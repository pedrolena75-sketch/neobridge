package dev.neobridge.mixin.ext;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
   @Unique
   private ResourceLocation neobridge$background;

   @Shadow
   public abstract int getContainerSlot();

   public int getSlotIndex() {
      return this.getContainerSlot();
   }

   public boolean isSameInventory(Slot other) {
      return ((Slot)(Object)this).container == other.container;
   }

   // icone do slot vazio (silhueta da armadura, escudo...)
   public Slot setBackground(ResourceLocation sprite) {
      this.neobridge$background = sprite;
      return (Slot)(Object)this;
   }

   @Inject(method = "getNoItemIcon", at = @At("HEAD"), cancellable = true)
   private void neobridge$background(CallbackInfoReturnable<ResourceLocation> cir) {
      if (this.neobridge$background != null) {
         cir.setReturnValue(this.neobridge$background);
      }
   }
}
