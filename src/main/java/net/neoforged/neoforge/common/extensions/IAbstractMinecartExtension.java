/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart;

public interface IAbstractMinecartExtension {
   private AbstractMinecart self() {
      return (AbstractMinecart)this;
   }

   default BlockPos getCurrentRailPosition() {
      int x = Mth.floor(this.self().getX());
      int y = Mth.floor(this.self().getY());
      int z = Mth.floor(this.self().getZ());
      BlockPos pos = new BlockPos(x, y - 1, z);
      return this.self().level().getBlockState(pos).is(BlockTags.RAILS) ? pos : new BlockPos(x, y, z);
   }

   default double getMaxSpeedWithRail() {
      return this.self().isInWater() ? 0.2 : 0.4;
   }

   default void moveMinecartOnRail(BlockPos pos) {
   }

   default boolean canBeRidden() {
      return this.self().isRideable();
   }

   default boolean canUseRail() {
      return true;
   }

   default void setCanUseRail(boolean use) {
   }

   default boolean shouldDoRailFunctions() {
      return true;
   }

   default double getSlopeAdjustment() {
      return 0.0078125;
   }

   default float getMaxCartSpeedOnRail() {
      return 1.2F;
   }

   default boolean isPoweredCart() {
      return this.self().isFurnace();
   }
}
