package dev.neobridge.mixin.ext.client;

import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// Cor do texto que o NeoForge adiciona aos widgets: -1 quer dizer "por definir"
@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin implements net.neoforged.neoforge.client.extensions.IAbstractWidgetExtension {
   @Shadow
   public boolean active;
   public int packedFGColor = -1;

   public int getFGColor() {
      return this.packedFGColor != -1 ? this.packedFGColor : (this.active ? 16777215 : 10526880);
   }

   public void setFGColor(int color) {
      this.packedFGColor = color;
   }

   public void clearFGColor() {
      this.packedFGColor = -1;
   }
}
