package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.NeoBridge;
import java.util.function.Consumer;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O jogo confirma que cada registo tem o seu valor por omissao. O NeoForge so o faz antes dos mods; o Fabric repete-o
 * no fim, e um registo de mod sem esse valor fechava o jogo.
 */
@Mixin(BuiltInRegistries.class)
abstract class RegistryValidateMixin {
   @WrapOperation(
      method = "validate",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;forEach(Ljava/util/function/Consumer;)V")
   )
   private static void neobridge$skipMissingDefault(Registry<?> registry, Consumer<Object> check, Operation<Void> original) {
      original.call(registry, (Consumer<Object>)r -> {
         if (r instanceof DefaultedRegistry<?> d && !"minecraft".equals(d.key().location().getNamespace()) && !d.containsKey(d.getDefaultKey())) {
            NeoBridge.LOG.warn("O registo {} ficou sem o valor por omissao {}", d.key().location(), d.getDefaultKey());
         } else {
            check.accept(r);
         }
      });
   }
}
