package dev.neobridge.mixin.client;

import java.util.List;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.client.renderer.ShaderProgram;
import net.neoforged.neoforge.client.CoreShaderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Shaders de mods: o NeoForge faz patch ao ShaderManager.apply para ler a lista do CoreShaderManager dele, que e a do
 * vanilla mais o que os mods acrescentaram no RegisterShadersEvent. Aqui o mesmo efeito, por redirecao da chamada.
 */
@Mixin(ShaderManager.class)
public class ShaderManagerMixin {
   @Redirect(
      method = "apply(Lnet/minecraft/client/renderer/ShaderManager$Configs;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CoreShaders;getProgramsToPreload()Ljava/util/List;")
   )
   private List<ShaderProgram> neobridge$incluiShadersDeMods() {
      return CoreShaderManager.getProgramsToPreload();
   }
}
