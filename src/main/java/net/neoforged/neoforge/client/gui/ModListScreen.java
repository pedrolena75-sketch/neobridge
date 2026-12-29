package net.neoforged.neoforge.client.gui;

import java.util.Comparator;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.widget.ModListWidget;

/** A lista dos mods NeoForge e Forge: nome e versao a esquerda, descricao a direita. */
public class ModListScreen extends Screen {
   private static final int PADDING = 8;
   private final Screen parentScreen;
   private ModListWidget modList;
   private ModListWidget.ModEntry selected;
   private Button configButton;

   public ModListScreen(Screen parentScreen) {
      super(Component.translatable("neoforge.configuration.uitext.modlist"));
      this.parentScreen = parentScreen;
   }

   @Override
   public void init() {
      String chosen = this.selected == null ? null : this.selected.getContainer().getModId();
      this.selected = null;
      int listWidth = Math.min(220, this.width / 3);
      this.modList = this.addRenderableWidget(new ModListWidget(this, listWidth, 28, this.height - 36));
      this.modList.setX(PADDING);
      this.configButton = this.addRenderableWidget(
         Button.builder(Component.translatable("neoforge.configuration.uitext.edit"), b -> this.displayModConfig())
            .bounds(this.width / 2 - 154, this.height - 28, 150, 20)
            .build()
      );
      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(this.width / 2 + 4, this.height - 28, 150, 20).build());
      for (ModListWidget.ModEntry entry : this.modList.children()) {
         if (entry.getContainer().getModId().equals(chosen)) {
            this.modList.setSelected(entry);
            this.setSelected(entry);
         }
      }

      this.updateConfigButton();
   }

   public <T extends ObjectSelectionList.Entry<T>> void buildModList(Consumer<T> consumer, Function<ModContainer, T> newEntry) {
      ModList.get()
         .getSortedMods()
         .stream()
         .sorted(Comparator.comparing(mod -> mod.neobridge$displayName().toLowerCase(Locale.ROOT)))
         .forEach(mod -> consumer.accept(newEntry.apply(mod)));
   }

   private void displayModConfig() {
      IConfigScreenFactory.getForMod(this.selected.getInfo())
         .ifPresent(factory -> this.minecraft.setScreen(factory.createScreen(this.selected.getContainer(), this)));
   }

   private void updateConfigButton() {
      this.configButton.active = this.selected != null && IConfigScreenFactory.getForMod(this.selected.getInfo()).isPresent();
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
      if (this.selected != null) {
         ModContainer mod = this.selected.getContainer();
         int x = this.modList.getRight() + PADDING;
         int width = this.width - x - PADDING;
         graphics.enableScissor(x, 28, x + width, this.height - 36);
         graphics.drawString(this.font, mod.neobridge$displayName(), x, 32, 0xFFFFFF);
         graphics.drawString(this.font, mod.getModId() + " " + mod.neobridge$version(), x, 44, 0xAAAAAA);
         graphics.drawWordWrap(this.font, Component.literal(mod.getModInfo().getDescription().strip()), x, 62, width, 0xDDDDDD);
         graphics.disableScissor();
      }
   }

   public Minecraft getMinecraftInstance() {
      return this.minecraft;
   }

   public Font getFontRenderer() {
      return this.font;
   }

   public void setSelected(ModListWidget.ModEntry entry) {
      this.selected = entry;
      this.updateConfigButton();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parentScreen);
   }
}
