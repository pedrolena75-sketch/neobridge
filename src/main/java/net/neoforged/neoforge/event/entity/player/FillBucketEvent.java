/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.Cancelable;
import net.neoforged.bus.api.Event.HasResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@HasResult
public class FillBucketEvent extends PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private final ItemStack current;
   private final Level level;
   @Nullable
   private final HitResult target;
   private ItemStack result;

   public FillBucketEvent(Player player, @NotNull ItemStack current, Level level, @Nullable HitResult target) {
      super(player);
      this.current = current;
      this.level = level;
      this.target = target;
   }

   @NotNull
   public ItemStack getEmptyBucket() {
      return this.current;
   }

   public Level getLevel() {
      return this.level;
   }

   @Nullable
   public HitResult getTarget() {
      return this.target;
   }

   @NotNull
   public ItemStack getFilledBucket() {
      return this.result;
   }

   public void setFilledBucket(@NotNull ItemStack bucket) {
      this.result = bucket;
   }
}
