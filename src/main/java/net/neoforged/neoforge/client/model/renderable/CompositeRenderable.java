package net.neoforged.neoforge.client.model.renderable;

public class CompositeRenderable implements net.neoforged.neoforge.client.model.renderable.IRenderable<net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Transforms> {
   private java.util.List<net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Component> components;
   private CompositeRenderable() {
      this.components = null;
   }
   public void render(com.mojang.blaze3d.vertex.PoseStack p0, net.minecraft.client.renderer.MultiBufferSource p1, net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup p2, int p3, int p4, float p5, net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Transforms p6) {
   }
   public static net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Builder builder() {
      return null;
   }

   public static class Builder {
      private net.neoforged.neoforge.client.model.renderable.CompositeRenderable renderable;
      private Builder() {
         this.renderable = null;
      }
      public net.neoforged.neoforge.client.model.renderable.CompositeRenderable.PartBuilder<net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Builder> child(java.lang.String p0) {
         return null;
      }
      public net.neoforged.neoforge.client.model.renderable.CompositeRenderable get() {
         return null;
      }
   }

   static class Component {
      private java.lang.String name;
      private java.util.List<net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Component> children;
      private java.util.List<net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Mesh> meshes;
      public Component(java.lang.String p0) {
         this.name = p0;
         this.children = null;
         this.meshes = null;
      }
      public void render(com.mojang.blaze3d.vertex.PoseStack p0, net.minecraft.client.renderer.MultiBufferSource p1, net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup p2, int p3, int p4, net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Transforms p5) {
      }
   }

   static class Mesh {
      private net.minecraft.resources.ResourceLocation texture;
      private java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> quads;
      public Mesh(net.minecraft.resources.ResourceLocation p0) {
         this.texture = p0;
         this.quads = null;
      }
      public void render(com.mojang.blaze3d.vertex.PoseStack p0, net.minecraft.client.renderer.MultiBufferSource p1, net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup p2, int p3, int p4) {
      }
   }

   public static class PartBuilder<T> {
      private T parent;
      private net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Component component;
      private PartBuilder(T p0, net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Component p1) {
         this.parent = p0;
         this.component = p1;
      }
      public net.neoforged.neoforge.client.model.renderable.CompositeRenderable.PartBuilder<net.neoforged.neoforge.client.model.renderable.CompositeRenderable.PartBuilder<T>> child(java.lang.String p0) {
         return null;
      }
      public net.neoforged.neoforge.client.model.renderable.CompositeRenderable.PartBuilder<T> addMesh(net.minecraft.resources.ResourceLocation p0, java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> p1) {
         return null;
      }
      public T end() {
         return null;
      }
   }

   public static class Transforms {
      public static final net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Transforms EMPTY = null;
      private com.google.common.collect.ImmutableMap<java.lang.String, org.joml.Matrix4f> parts;
      private Transforms(com.google.common.collect.ImmutableMap<java.lang.String, org.joml.Matrix4f> p0) {
         this.parts = p0;
      }
      public static net.neoforged.neoforge.client.model.renderable.CompositeRenderable.Transforms of(com.google.common.collect.ImmutableMap<java.lang.String, org.joml.Matrix4f> p0) {
         return null;
      }
      public org.joml.Matrix4f getTransform(java.lang.String p0) {
         return null;
      }
   }
}
