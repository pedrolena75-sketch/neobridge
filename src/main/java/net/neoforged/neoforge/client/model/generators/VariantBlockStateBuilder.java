/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import com.google.gson.JsonObject;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class VariantBlockStateBuilder implements IGeneratedBlockState {
   private final Block owner;

   VariantBlockStateBuilder(Block owner) {
      this.owner = owner;
   }

   public Block getOwner() {
      return this.owner;
   }

   @Override
   public JsonObject toJson() {
      throw ExistingFileHelper.unsupported();
   }

   public VariantBlockStateBuilder addModels(VariantBlockStateBuilder.PartialBlockstate state, ConfiguredModel... models) {
      return this;
   }

   public java.util.Map<VariantBlockStateBuilder.PartialBlockstate, Object> getModels() {
      return java.util.Map.of();
   }

   public VariantBlockStateBuilder.PartialBlockstate partialState() {
      return new VariantBlockStateBuilder.PartialBlockstate(this.owner, this);
   }

   public VariantBlockStateBuilder forAllStates(Function<BlockState, ConfiguredModel[]> mapper) {
      return this;
   }

   public VariantBlockStateBuilder forAllStatesExcept(Function<BlockState, ConfiguredModel[]> mapper, Property<?>... ignored) {
      return this;
   }

   public static class PartialBlockstate {
      private final Block owner;
      private final VariantBlockStateBuilder outerBuilder;

      PartialBlockstate(Block owner, VariantBlockStateBuilder outerBuilder) {
         this.owner = owner;
         this.outerBuilder = outerBuilder;
      }

      public <T extends Comparable<T>> VariantBlockStateBuilder.PartialBlockstate with(Property<T> prop, T value) {
         return this;
      }

      public ConfiguredModel.Builder<VariantBlockStateBuilder> modelForState() {
         return new ConfiguredModel.Builder<>(models -> this.outerBuilder, java.util.List.of());
      }

      public VariantBlockStateBuilder setModels(ConfiguredModel... models) {
         return this.outerBuilder;
      }

      public VariantBlockStateBuilder addModels(ConfiguredModel... models) {
         return this.outerBuilder;
      }
   }
}
