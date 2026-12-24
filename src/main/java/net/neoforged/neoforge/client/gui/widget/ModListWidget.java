package net.neoforged.neoforge.client.gui.widget;

public class ModListWidget extends net.minecraft.client.gui.components.ObjectSelectionList<net.neoforged.neoforge.client.gui.widget.ModListWidget.ModEntry> {
   private static final net.minecraft.resources.ResourceLocation VERSION_CHECK_ICONS = null;
   private int listWidth;
   private net.neoforged.neoforge.client.gui.ModListScreen parent;
   public ModListWidget(net.neoforged.neoforge.client.gui.ModListScreen p0, int p1, int p2, int p3) {
      super((net.minecraft.client.Minecraft)null, 0, 0, 0, 0);
      this.listWidth = p1;
   }
   private static java.lang.String stripControlCodes(java.lang.String p0) {
      return null;
   }
   protected int getScrollbarPosition() {
      return 0;
   }
   public int getRowWidth() {
      return 0;
   }
   public void refreshList() {
   }

   public static class ModEntry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<net.neoforged.neoforge.client.gui.widget.ModListWidget.ModEntry> {
      private net.neoforged.fml.ModContainer container;
      private net.neoforged.neoforge.client.gui.ModListScreen parent;
      ModEntry(net.neoforged.neoforge.client.gui.widget.ModListWidget p0, net.neoforged.fml.ModContainer p1, net.neoforged.neoforge.client.gui.ModListScreen p2) {
         this.container = p1;
         this.parent = p2;
      }
      public net.minecraft.network.chat.Component getNarration() {
         return null;
      }
      public void render(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, boolean p8, float p9) {
      }
      public boolean mouseClicked(double p0, double p1, int p2) {
         return false;
      }
      public void setFocused(boolean p0) {
      }
      public boolean isFocused() {
         return false;
      }
      public net.neoforged.neoforgespi.language.IModInfo getInfo() {
         return null;
      }
      public net.neoforged.fml.ModContainer getContainer() {
         return this.container;
      }
   }
}
