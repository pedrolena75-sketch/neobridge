package dev.neobridge.mixin.client;

import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * No NeoForge o getTransforms tem um valor por omissao; no vanilla e abstrato. Os modelos de mods que nao o escrevem
 * (a Mob Soul do Draconic Evolution) davam AbstractMethodError em quem o chama, como o item caido no chao.
 */
@Mixin(BakedModel.class)
public interface BakedModelTransformsMixin {
   /**
    * @author NeoBridge
    * @reason no vanilla nao tem corpo, nao ha codigo que se perca
    */
   @Overwrite
   default ItemTransforms getTransforms() {
      return ItemTransforms.NO_TRANSFORMS;
   }
}
