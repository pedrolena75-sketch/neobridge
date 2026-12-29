package dev.neobridge.compat.client;

import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.phys.AABB;

/** A caixa em que cada renderer do jogo desenha. So ha conta para os que saem do proprio bloco (o raio do farol, a outra metade do bau). */
public final class RendererBoxes {
   private RendererBoxes() {
   }

   public static AABB of(Object renderer, BlockEntity blockEntity) {
      BlockPos pos = blockEntity.getBlockPos();
      AABB box = new AABB(pos);
      Block block = blockEntity.getBlockState().getBlock();
      if (renderer instanceof PistonHeadRenderer || renderer instanceof StructureBlockRenderer) {
         return dev.neobridge.compat.VanillaStatics.AABB_INFINITE;
      } else if (renderer instanceof TheEndGatewayRenderer) {
         return blockEntity instanceof TheEndGatewayBlockEntity gateway && (gateway.isSpawning() || gateway.isCoolingDown()) ? dev.neobridge.compat.VanillaStatics.AABB_INFINITE : box;
      } else if (renderer instanceof BeaconRenderer) {
         return box.setMaxY(BeaconRenderer.MAX_RENDER_Y);
      } else if (renderer instanceof ChestRenderer) {
         return AABB.encapsulatingFullBlocks(pos.offset(-1, 0, -1), pos.offset(1, 1, 1));
      } else if (renderer instanceof BannerRenderer) {
         return AABB.encapsulatingFullBlocks(pos, block instanceof BannerBlock ? pos.above() : pos.below());
      } else if (renderer instanceof SpawnerRenderer || renderer instanceof TrialSpawnerRenderer) {
         return box.inflate(1.0);
      } else if (renderer instanceof ShulkerBoxRenderer) {
         return box.inflate(0.5);
      } else if (renderer instanceof BrushableBlockRenderer) {
         return box.inflate(0.25);
      } else if (renderer instanceof ConduitRenderer) {
         return box.inflate(0.0, 0.25, 0.0);
      } else if (renderer instanceof EnchantTableRenderer || renderer instanceof LecternRenderer) {
         return box.expandTowards(0.0, 0.5, 0.0);
      } else if (renderer instanceof DecoratedPotRenderer) {
         return box.expandTowards(0.0, 0.3, 0.0);
      } else if (renderer instanceof AbstractSignRenderer && block instanceof StandingSignBlock) {
         return box.expandTowards(0.0, 0.125, 0.0);
      } else if (renderer instanceof SkullBlockRenderer && block instanceof AbstractSkullBlock skull && skull.getType() == SkullBlock.Types.DRAGON) {
         return new AABB(pos.getX() - 0.75, pos.getY() - 0.35, pos.getZ() - 0.75, pos.getX() + 1.75, pos.getY() + 1.0, pos.getZ() + 1.75);
      }

      return box;
   }
}
