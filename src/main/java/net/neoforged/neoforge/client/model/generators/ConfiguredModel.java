/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ConfiguredModel {
   public static final int DEFAULT_WEIGHT = 1;
   public final ModelFile model;
   public final int rotationX;
   public final int rotationY;
   public final boolean uvLock;
   public final int weight;

   public ConfiguredModel(ModelFile model, int rotationX, int rotationY, boolean uvLock, int weight) {
      this.model = model;
      this.rotationX = rotationX;
      this.rotationY = rotationY;
      this.uvLock = uvLock;
      this.weight = weight;
   }

   public ConfiguredModel(ModelFile model, int rotationX, int rotationY, boolean uvLock) {
      this(model, rotationX, rotationY, uvLock, DEFAULT_WEIGHT);
   }

   public ConfiguredModel(ModelFile model) {
      this(model, 0, 0, false);
   }

   public static ConfiguredModel.Builder<?> builder() {
      return new ConfiguredModel.Builder<>(models -> null, List.of());
   }

   public static ConfiguredModel[] allYRotations(ModelFile model, int x, boolean uvlock) {
      return new ConfiguredModel[]{new ConfiguredModel(model, x, 0, uvlock), new ConfiguredModel(model, x, 90, uvlock), new ConfiguredModel(model, x, 180, uvlock), new ConfiguredModel(model, x, 270, uvlock)};
   }

   public static class Builder<T> {
      private final Function<ConfiguredModel[], T> callback;
      private final List<ConfiguredModel> otherModels;
      private ModelFile model;
      private int rotationX;
      private int rotationY;
      private boolean uvLock;
      private int weight = DEFAULT_WEIGHT;

      Builder(Function<ConfiguredModel[], T> callback, List<ConfiguredModel> prevModels) {
         this.callback = callback;
         this.otherModels = prevModels;
      }

      public ConfiguredModel.Builder<T> modelFile(ModelFile model) {
         this.model = model;
         return this;
      }

      public ConfiguredModel.Builder<T> rotationX(int value) {
         this.rotationX = value;
         return this;
      }

      public ConfiguredModel.Builder<T> rotationY(int value) {
         this.rotationY = value;
         return this;
      }

      public ConfiguredModel.Builder<T> uvLock(boolean value) {
         this.uvLock = value;
         return this;
      }

      public ConfiguredModel.Builder<T> weight(int value) {
         this.weight = value;
         return this;
      }

      public ConfiguredModel buildLast() {
         return new ConfiguredModel(this.model, this.rotationX, this.rotationY, this.uvLock, this.weight);
      }

      public ConfiguredModel[] build() {
         List<ConfiguredModel> all = new ArrayList<>(this.otherModels);
         all.add(this.buildLast());
         return all.toArray(ConfiguredModel[]::new);
      }

      public T addModel() {
         return this.callback.apply(this.build());
      }

      public ConfiguredModel.Builder<T> nextModel() {
         return new ConfiguredModel.Builder<>(this.callback, List.of(this.build()));
      }
   }
}
