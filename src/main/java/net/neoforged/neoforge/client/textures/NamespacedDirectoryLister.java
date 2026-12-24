package net.neoforged.neoforge.client.textures;

public final class NamespacedDirectoryLister implements net.minecraft.client.renderer.texture.atlas.SpriteSource {
   private java.lang.String namespace;
   private java.lang.String sourcePath;
   private java.lang.String idPrefix;
   private static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.client.textures.NamespacedDirectoryLister> CODEC = null;
   public static final net.minecraft.resources.ResourceLocation ID = null;
   public static final net.minecraft.client.renderer.texture.atlas.SpriteSourceType TYPE = null;
   public NamespacedDirectoryLister(java.lang.String p0, java.lang.String p1, java.lang.String p2) {
      this.namespace = p0;
      this.sourcePath = p1;
      this.idPrefix = p2;
   }
   public void run(net.minecraft.server.packs.resources.ResourceManager p0, net.minecraft.client.renderer.texture.atlas.SpriteSource.Output p1) {
   }
   public net.minecraft.client.renderer.texture.atlas.SpriteSourceType type() {
      return (net.minecraft.client.renderer.texture.atlas.SpriteSourceType)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.texture.atlas.SpriteSourceType.class, this, NamespacedDirectoryLister.class, "net/neoforged/neoforge/client/textures/NamespacedDirectoryLister", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NamespacedDirectoryLister.class, "net/neoforged/neoforge/client/textures/NamespacedDirectoryLister", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.lang.String namespace() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NamespacedDirectoryLister.class, "net/neoforged/neoforge/client/textures/NamespacedDirectoryLister", "namespace");
   }
   public java.lang.String sourcePath() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NamespacedDirectoryLister.class, "net/neoforged/neoforge/client/textures/NamespacedDirectoryLister", "sourcePath");
   }
   public java.lang.String idPrefix() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NamespacedDirectoryLister.class, "net/neoforged/neoforge/client/textures/NamespacedDirectoryLister", "idPrefix");
   }
}
