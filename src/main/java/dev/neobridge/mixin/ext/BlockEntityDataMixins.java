package dev.neobridge.mixin.ext;

import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import org.spongepowered.asm.mixin.Mixin;

/** O ModelData de um block entity vai na copia que a Fabric API tira antes de redesenhar o mundo. */
public final class BlockEntityDataMixins {
   private BlockEntityDataMixins() {
   }
   /** Prioridade acima da Fabric API: com a mesma, o metodo dela ficava e o nosso era saltado. */
   @Mixin(value = BlockEntity.class, priority = 1500)
   public abstract static class Data implements RenderDataBlockEntity {
      @Override
      public Object getRenderData() {
         ModelData data = ((IBlockEntityExtension)this).getModelData();
         return data == ModelData.EMPTY ? null : data;
      }
   }
}
