package net.neoforged.neoforge.client.model.renderable;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Modelo feito de pecas com nome ("braco", "braco/mao"), que se podem mexer uma a uma ao desenhar. */
public class CompositeRenderable implements IRenderable<CompositeRenderable.Transforms> {
   private final List<CompositeRenderable.Component> components = new ArrayList<>();

   private CompositeRenderable() {
   }

   @Override
   public void render(
      PoseStack poseStack, MultiBufferSource bufferSource, ITextureRenderTypeLookup lookup, int light, int overlay, float partialTick, CompositeRenderable.Transforms context
   ) {
      for (CompositeRenderable.Component component : this.components) {
         component.render(poseStack, bufferSource, lookup, light, overlay, context);
      }
   }

   public static CompositeRenderable.Builder builder() {
      return new CompositeRenderable.Builder();
   }

   public static class Builder {
      private final CompositeRenderable renderable = new CompositeRenderable();

      private Builder() {
      }

      public CompositeRenderable.PartBuilder<CompositeRenderable.Builder> child(String name) {
         CompositeRenderable.Component child = new CompositeRenderable.Component(name);
         this.renderable.components.add(child);
         return new CompositeRenderable.PartBuilder<>(this, child);
      }

      public CompositeRenderable get() {
         return this.renderable;
      }
   }

   static class Component {
      private final String name;
      private final List<CompositeRenderable.Component> children = new ArrayList<>();
      private final List<CompositeRenderable.Mesh> meshes = new ArrayList<>();

      public Component(String name) {
         this.name = name;
      }

      public void render(
         PoseStack poseStack, MultiBufferSource bufferSource, ITextureRenderTypeLookup lookup, int light, int overlay, CompositeRenderable.Transforms context
      ) {
         Matrix4f transform = context.getTransform(this.name);
         if (transform != null) {
            poseStack.pushPose();
            poseStack.mulPose(transform);
         }
         for (CompositeRenderable.Component child : this.children) {
            child.render(poseStack, bufferSource, lookup, light, overlay, context);
         }
         for (CompositeRenderable.Mesh mesh : this.meshes) {
            mesh.render(poseStack, bufferSource, lookup, light, overlay);
         }
         if (transform != null) {
            poseStack.popPose();
         }
      }
   }

   static class Mesh {
      private final ResourceLocation texture;
      private final List<BakedQuad> quads = new ArrayList<>();

      public Mesh(ResourceLocation texture) {
         this.texture = texture;
      }

      public void render(PoseStack poseStack, MultiBufferSource bufferSource, ITextureRenderTypeLookup lookup, int light, int overlay) {
         VertexConsumer buffer = bufferSource.getBuffer(lookup.get(this.texture));
         for (BakedQuad quad : this.quads) {
            buffer.putBulkData(poseStack.last(), quad, 1.0F, 1.0F, 1.0F, 1.0F, light, overlay);
         }
      }
   }

   public static class PartBuilder<T> {
      private final T parent;
      private final CompositeRenderable.Component component;

      private PartBuilder(T parent, CompositeRenderable.Component component) {
         this.parent = parent;
         this.component = component;
      }

      public CompositeRenderable.PartBuilder<CompositeRenderable.PartBuilder<T>> child(String name) {
         CompositeRenderable.Component child = new CompositeRenderable.Component(this.component.name + "/" + name);
         this.component.children.add(child);
         return new CompositeRenderable.PartBuilder<>(this, child);
      }

      public CompositeRenderable.PartBuilder<T> addMesh(ResourceLocation texture, List<BakedQuad> quads) {
         CompositeRenderable.Mesh mesh = new CompositeRenderable.Mesh(texture);
         mesh.quads.addAll(quads);
         this.component.meshes.add(mesh);
         return this;
      }

      public T end() {
         return this.parent;
      }
   }

   public static class Transforms {
      public static final CompositeRenderable.Transforms EMPTY = new CompositeRenderable.Transforms(ImmutableMap.of());
      private final ImmutableMap<String, Matrix4f> parts;

      private Transforms(ImmutableMap<String, Matrix4f> parts) {
         this.parts = parts;
      }

      public static CompositeRenderable.Transforms of(ImmutableMap<String, Matrix4f> parts) {
         return new CompositeRenderable.Transforms(parts);
      }

      public Matrix4f getTransform(String part) {
         return this.parts.get(part);
      }
   }
}
