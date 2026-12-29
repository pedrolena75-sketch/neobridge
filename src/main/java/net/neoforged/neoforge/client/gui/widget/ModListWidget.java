package net.neoforged.neoforge.client.gui.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ModListScreen;
import net.neoforged.neoforgespi.language.IModInfo;

public class ModListWidget extends ObjectSelectionList<ModListWidget.ModEntry> {
   private final int listWidth;
   private final ModListScreen parent;

   public ModListWidget(ModListScreen parent, int listWidth, int top, int bottom) {
      super(parent.getMinecraftInstance(), listWidth, bottom - top, top, parent.getFontRenderer().lineHeight * 2 + 8);
      this.parent = parent;
      this.listWidth = listWidth;
      this.refreshList();
   }

   @Override
   protected int getScrollbarPosition() {
      return this.getX() + this.listWidth - 6;
   }

   @Override
   public int getRowWidth() {
      return this.listWidth - 12;
   }

   public void refreshList() {
      this.clearEntries();
      this.parent.<ModEntry>buildModList(this::addEntry, mod -> new ModEntry(mod, this.parent));
   }

   public class ModEntry extends ObjectSelectionList.Entry<ModListWidget.ModEntry> {
      private final ModContainer container;
      private final ModListScreen parent;

      ModEntry(ModContainer container, ModListScreen parent) {
         this.container = container;
         this.parent = parent;
      }

      @Override
      public Component getNarration() {
         return Component.translatable("narrator.select", this.container.neobridge$displayName());
      }

      @Override
      public void render(
         GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick
      ) {
         Font font = this.parent.getFontRenderer();
         graphics.drawString(font, font.plainSubstrByWidth(this.container.neobridge$displayName(), width - 6), left + 3, top + 2, 0xFFFFFF, false);
         graphics.drawString(font, font.plainSubstrByWidth(this.container.neobridge$version(), width - 6), left + 3, top + 4 + font.lineHeight, 0xAAAAAA, false);
      }

      @Override
      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         ModListWidget.this.setSelected(this);
         this.parent.setSelected(this);
         return true;
      }

      @Override
      public void setFocused(boolean focused) {
         if (focused) {
            this.parent.setSelected(this);
         }
      }

      @Override
      public boolean isFocused() {
         return ModListWidget.this.getSelected() == this;
      }

      public IModInfo getInfo() {
         return this.container.getModInfo();
      }

      public ModContainer getContainer() {
         return this.container;
      }
   }
}
