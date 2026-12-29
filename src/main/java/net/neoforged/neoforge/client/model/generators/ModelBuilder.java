/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import java.util.function.BiConsumer;
import net.minecraft.world.item.ItemDisplayContext;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Esqueleto da API de datagen de modelos (ver ExistingFileHelper). */
public class ModelBuilder<T extends ModelBuilder<T>> extends ModelFile {
   protected final ExistingFileHelper existingFileHelper;

   protected ModelBuilder(ResourceLocation outputLocation, ExistingFileHelper existingFileHelper) {
      super(outputLocation);
      this.existingFileHelper = existingFileHelper;
   }

   @SuppressWarnings("unchecked")
   T self() {
      return (T)this;
   }

   @Override
   protected boolean exists() {
      return true;
   }

   public T parent(ModelFile parent) {
      return this.self();
   }

   public T texture(String key, String texture) {
      return this.self();
   }

   public T texture(String key, ResourceLocation texture) {
      return this.self();
   }

   public T renderType(String renderType) {
      return this.self();
   }

   public T renderType(ResourceLocation renderType) {
      return this.self();
   }

   public T ao(boolean ao) {
      return this.self();
   }

   public ModelBuilder<T>.ElementBuilder element() {
      throw ExistingFileHelper.unsupported();
   }

   public <L extends CustomLoaderBuilder<T>> L customLoader(BiFunction<T, ExistingFileHelper, L> customLoaderFactory) {
      throw ExistingFileHelper.unsupported();
   }

   public class ElementBuilder {
      public ModelBuilder<T>.ElementBuilder from(float x, float y, float z) {
         return this;
      }

      public ModelBuilder<T>.ElementBuilder to(float x, float y, float z) {
         return this;
      }

      public ModelBuilder<T>.ElementBuilder.FaceBuilder face(Direction dir) {
         return new FaceBuilder();
      }

      public ModelBuilder<T>.ElementBuilder faces(BiConsumer<Direction, ModelBuilder<T>.ElementBuilder.FaceBuilder> action) {
         return this;
      }

      public ModelBuilder<T>.ElementBuilder texture(String texture) {
         return this;
      }

      public T end() {
         return ModelBuilder.this.self();
      }

      public class FaceBuilder {
         public ModelBuilder<T>.ElementBuilder.FaceBuilder texture(String texture) {
            return this;
         }

         public ModelBuilder<T>.ElementBuilder.FaceBuilder uvs(float u1, float v1, float u2, float v2) {
            return this;
         }

         public ModelBuilder<T>.ElementBuilder.FaceBuilder tintindex(int index) {
            return this;
         }

         public ModelBuilder<T>.ElementBuilder end() {
            return ElementBuilder.this;
         }
      }
   }

   public ModelBuilder<T>.TransformsBuilder transforms() {
      return new ModelBuilder.TransformsBuilder();
   }

   /** As poses do item nas varias vistas. So existe para o datagen dos mods compilar e correr; nada e escrito. */
   public class TransformsBuilder {
      public ModelBuilder<T>.TransformsBuilder.TransformVecBuilder transform(ItemDisplayContext type) {
         return new TransformsBuilder.TransformVecBuilder();
      }

      public T end() {
         return ModelBuilder.this.self();
      }

      public class TransformVecBuilder {
         public ModelBuilder<T>.TransformsBuilder.TransformVecBuilder rotation(float x, float y, float z) {
            return this;
         }

         public ModelBuilder<T>.TransformsBuilder.TransformVecBuilder leftRotation(float x, float y, float z) {
            return this;
         }

         public ModelBuilder<T>.TransformsBuilder.TransformVecBuilder translation(float x, float y, float z) {
            return this;
         }

         public ModelBuilder<T>.TransformsBuilder.TransformVecBuilder scale(float sc) {
            return this;
         }

         public ModelBuilder<T>.TransformsBuilder.TransformVecBuilder scale(float x, float y, float z) {
            return this;
         }

         public ModelBuilder<T>.TransformsBuilder.TransformVecBuilder rightRotation(float x, float y, float z) {
            return this;
         }

         public ModelBuilder<T>.TransformsBuilder end() {
            return TransformsBuilder.this;
         }
      }
   }
}
