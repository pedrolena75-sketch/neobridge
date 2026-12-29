/*
 * Copyright (c) NeoForge and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.model.data;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * No NeoForge e aqui que ficam, bloco a bloco, os dados que os modelos dinamicos pedem ao mundo.
 *
 * <p>O NeoBridge nao guarda cache nenhuma: vai buscar os dados ao block entity no momento, que e o mesmo que o
 * {@code BlockAndTintGetter.getModelData(pos)} ja fazia. Antes isto respondia sempre o conjunto vazio, e quem
 * passasse por aqui — as particulas da CodeChickenLib, por exemplo — ficava sem os dados do seu proprio bloco.
 */
public class ModelDataManager {
   /** Para quem nao tem mundo: responde sempre vazio. */
   public static final ModelDataManager EMPTY_MANAGER = new ModelDataManager(null);

   private final BlockAndTintGetter level;

   private ModelDataManager(BlockAndTintGetter level) {
      this.level = level;
   }

   /** Um gestor ligado a este mundo. Objeto de um campo so, que nao escapa do sitio onde e chamado. */
   public static ModelDataManager of(BlockAndTintGetter level) {
      return level == null ? EMPTY_MANAGER : new ModelDataManager(level);
   }

   /** Nunca devolve nulo, ao contrario do NeoForge: ha mods que nao verificam e rebentariam aqui. */
   public ModelData getAt(BlockPos pos) {
      return this.getAtOrEmpty(pos);
   }

   public ModelData getAtOrEmpty(BlockPos pos) {
      return this.level == null ? ModelData.EMPTY : dev.neobridge.compat.VanillaStatics.blockModelData(this.level, pos);
   }

   /** Sem cache nao ha nada a invalidar; o que falta e o bloco voltar a ser desenhado com os dados novos. */
   public void requestRefresh(BlockEntity blockEntity) {
      Level world = blockEntity.getLevel();
      if (world != null && world.isClientSide) {
         BlockState state = blockEntity.getBlockState();
         world.sendBlockUpdated(blockEntity.getBlockPos(), state, state, 8);
      }
   }
}
