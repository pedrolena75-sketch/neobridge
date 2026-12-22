package net.neoforged.neoforge.client.model.data;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * No NeoForge e aqui que ficam, bloco a bloco, os dados que os modelos dinamicos pedem ao mundo.
 *
 * <p>O NeoBridge nao segue esses dados, por isso responde sempre o conjunto vazio. O que importa e o metodo existir:
 * quem o consulta — as particulas da CodeChickenLib, por exemplo — fica com a textura do costume em vez de levar com
 * um erro por o metodo nao estar la.
 */
public class ModelDataManager {
   /** Chega um so, que isto nao guarda estado nenhum. */
   public static final ModelDataManager EMPTY_MANAGER = new ModelDataManager();

   public ModelData getAt(BlockPos pos) {
      return ModelData.EMPTY;
   }

   public ModelData getAtOrEmpty(BlockPos pos) {
      return ModelData.EMPTY;
   }

   public void requestRefresh(BlockEntity blockEntity) {
   }
}
