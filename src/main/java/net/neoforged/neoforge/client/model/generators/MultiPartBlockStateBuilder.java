/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import com.google.gson.JsonObject;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class MultiPartBlockStateBuilder implements IGeneratedBlockState {
   private final Block owner;

   public MultiPartBlockStateBuilder(Block owner) {
      this.owner = owner;
   }

   public ConfiguredModel.Builder<MultiPartBlockStateBuilder.PartBuilder> part() {
      return new ConfiguredModel.Builder<>(models -> new MultiPartBlockStateBuilder.PartBuilder(), java.util.List.of());
   }

   @Override
   public JsonObject toJson() {
      throw ExistingFileHelper.unsupported();
   }

   public class PartBuilder {
      @SafeVarargs
      public final <T extends Comparable<T>> MultiPartBlockStateBuilder.PartBuilder condition(Property<T> prop, T... values) {
         return this;
      }

      public MultiPartBlockStateBuilder end() {
         return MultiPartBlockStateBuilder.this;
      }
   }
}
