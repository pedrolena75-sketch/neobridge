/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import dev.neobridge.ext.MenuBridge;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public interface IPlayerExtension {
   private Player self() {
      return (Player)this;
   }

   default OptionalInt openMenu(MenuProvider menuProvider, BlockPos pos) {
      return this.openMenu(menuProvider, buf -> buf.writeBlockPos(pos));
   }

   default OptionalInt openMenu(MenuProvider menuProvider, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
      return MenuBridge.openMenu(this.self(), menuProvider, extraDataWriter);
   }

   default boolean mayFly() {
      return this.self().getAbilities().mayfly;
   }

   default boolean isFakePlayer() {
      return this.self() instanceof net.fabricmc.fabric.api.entity.FakePlayer;
   }

   default float getDigSpeed(BlockState state, BlockPos pos) {
      return this.self().getDestroySpeed(state);
   }

   default boolean hasCorrectToolForDrops(BlockState state, net.minecraft.world.level.Level level, BlockPos pos) {
      return net.neoforged.neoforge.event.EventHooks.doPlayerHarvestCheck(this.self(), state, level, pos);
   }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   default boolean isCloseEnough(Entity entity, double dist) {
      Vec3 eye = self().getEyePosition();
      AABB aabb = entity.getBoundingBox().inflate(entity.getPickRadius());
      return aabb.distanceToSqr(eye) < dist * dist;
   }
}
