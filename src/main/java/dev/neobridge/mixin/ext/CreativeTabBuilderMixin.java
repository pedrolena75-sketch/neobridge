package dev.neobridge.mixin.ext;

import java.util.function.Function;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// CreativeModeTab.Builder.withTabFactory do NeoForge: abas com classe propria (o construtor super(builder) e
// traduzido pelo JarPatcher para o construtor vanilla)
@Mixin(CreativeModeTab.Builder.class)
public abstract class CreativeTabBuilderMixin {
   @Unique
   private Function<CreativeModeTab.Builder, CreativeModeTab> neobridge$tabFactory;

   public CreativeModeTab.Builder withTabFactory(Function<CreativeModeTab.Builder, CreativeModeTab> tabFactory) {
      this.neobridge$tabFactory = tabFactory;
      return (CreativeModeTab.Builder)(Object)this;
   }

   @Inject(method = "build", at = @At("HEAD"), cancellable = true)
   private void neobridge$useTabFactory(CallbackInfoReturnable<CreativeModeTab> cir) {
      Function<CreativeModeTab.Builder, CreativeModeTab> factory = this.neobridge$tabFactory;
      if (factory != null) {
         this.neobridge$tabFactory = null;
         cir.setReturnValue(factory.apply((CreativeModeTab.Builder)(Object)this));
      }
   }
}
