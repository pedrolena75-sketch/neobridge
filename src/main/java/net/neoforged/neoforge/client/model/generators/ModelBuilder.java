package net.neoforged.neoforge.client.model.generators;

import java.util.function.BiConsumer;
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
   private T self() {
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
}
