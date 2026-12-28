package net.neoforged.neoforge.client.gui;

public class GuiLayerManager {
   public static final float Z_SEPARATION = 200.0F;
   private java.util.List<net.neoforged.neoforge.client.gui.GuiLayerManager.NamedLayer> layers;
   private boolean initialized;
   public GuiLayerManager() {
      this.layers = null;
   }
   public net.neoforged.neoforge.client.gui.GuiLayerManager add(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.gui.LayeredDraw.Layer p1) {
      return (net.neoforged.neoforge.client.gui.GuiLayerManager)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.gui.GuiLayerManager.class, this, GuiLayerManager.class, "net/neoforged/neoforge/client/gui/GuiLayerManager", "add");
   }
   public net.neoforged.neoforge.client.gui.GuiLayerManager add(net.neoforged.neoforge.client.gui.GuiLayerManager p0, java.util.function.BooleanSupplier p1) {
      return (net.neoforged.neoforge.client.gui.GuiLayerManager)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.gui.GuiLayerManager.class, this, GuiLayerManager.class, "net/neoforged/neoforge/client/gui/GuiLayerManager", "add");
   }
   public void render(net.minecraft.client.gui.GuiGraphics p0, net.minecraft.client.DeltaTracker p1) {
   }
   private void renderInner(net.minecraft.client.gui.GuiGraphics p0, net.minecraft.client.DeltaTracker p1) {
   }
   public void initModdedLayers() {
   }
   public int getLayerCount() {
      return 0;
   }

   public final static class NamedLayer {
      private net.minecraft.resources.ResourceLocation name;
      private net.minecraft.client.gui.LayeredDraw.Layer layer;
      public NamedLayer(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.gui.LayeredDraw.Layer p1) {
         this.name = p0;
         this.layer = p1;
      }
      public final java.lang.String toString() {
         return "NamedLayer[name=" + this.name + ", layer=" + this.layer + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.name, this.layer);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof NamedLayer other && java.util.Objects.equals(this.name, other.name) && java.util.Objects.equals(this.layer, other.layer);
      }
      public net.minecraft.resources.ResourceLocation name() {
         return this.name;
      }
      public net.minecraft.client.gui.LayeredDraw.Layer layer() {
         return this.layer;
      }
   }
}
