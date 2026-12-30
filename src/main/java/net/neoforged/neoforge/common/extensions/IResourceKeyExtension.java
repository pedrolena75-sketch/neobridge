/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.extensions;

import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IResourceKeyExtension<T> {
   private ResourceKey<T> self() {
      return (ResourceKey<T>)this;
   }

   default Holder<T> getOrThrow(BlockEntity blockEntity) {
      return this.getOrThrow(blockEntity.getLevel());
   }

   default Holder<T> getOrThrow(Entity entity) {
      return this.getOrThrow(entity.registryAccess());
   }

   default Holder<T> getOrThrow(Level level) {
      return this.getOrThrow(level.registryAccess());
   }

   default Holder<T> getOrThrow(RegistryAccess registryAccess) {
      Objects.requireNonNull(registryAccess, "registryAccess was null");
      return registryAccess.lookupOrThrow(this.self().registryKey()).getOrThrow(this.self());
   }
}
