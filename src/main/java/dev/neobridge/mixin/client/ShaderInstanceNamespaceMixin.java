package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.impl.client.rendering.FabricShaderProgram;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Como no NeoForge, um shader com nome de outro namespace ("codechickenlib:foo") le
 * codechickenlib:shaders/core/foo.json. A Fabric API so o faz para o FabricShaderProgram, que e final; subclasses de
 * mods NeoForge (o CCShaderInstance do CodeChickenLib) ficavam com "minecraft:shaders/core/codechickenlib:foo.json",
 * um caminho invalido. Os ficheiros .vsh/.fsh com namespace ja sao tratados pela Fabric API para qualquer shader.
 */
@Mixin(ShaderInstance.class)
abstract class ShaderInstanceNamespaceMixin {
   @Shadow
   @Final
   private String name;

   @WrapOperation(
      method = "<init>",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;withDefaultNamespace(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"),
      allow = 1
   )
   private ResourceLocation neobridge$namespacedShader(String id, Operation<ResourceLocation> original) {
      if (this.name.indexOf(':') >= 0 && !((Object)this instanceof FabricShaderProgram)) {
         return FabricShaderProgram.rewriteAsId(id, this.name);
      }

      return original.call(id);
   }
}
