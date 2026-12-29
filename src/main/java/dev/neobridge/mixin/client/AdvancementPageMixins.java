package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.ext.AdvancementPages;
import java.util.Locale;
import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Com muitos mods os separadores de progressos nao cabem todos: o NeoForge divide-os por paginas. */
public final class AdvancementPageMixins {
   private AdvancementPageMixins() {
   }

   @Mixin(AdvancementTab.class)
   public abstract static class Tab {
      @Unique
      private int neobridge$page;

      public int getPage() {
         return this.neobridge$page;
      }

      @WrapMethod(method = "create")
      private static AdvancementTab neobridge$create(
         Minecraft minecraft, AdvancementsScreen screen, int index, AdvancementNode root, Operation<AdvancementTab> original
      ) {
         AdvancementTab tab = original.call(minecraft, screen, index % AdvancementPages.PER_PAGE, root);
         if (tab != null) {
            ((Tab)(Object)tab).neobridge$page = index / AdvancementPages.PER_PAGE;
         }

         return tab;
      }

      @Inject(method = {"drawTab", "drawIcon"}, at = @At("HEAD"), cancellable = true)
      private void neobridge$otherPage(CallbackInfo ci) {
         if (this.neobridge$page != AdvancementPages.current) {
            ci.cancel();
         }
      }

      @ModifyReturnValue(method = "isMouseOver", at = @At("RETURN"))
      private boolean neobridge$over(boolean over) {
         return over && this.neobridge$page == AdvancementPages.current;
      }
   }

   @Mixin(AdvancementsScreen.class)
   public abstract static class Buttons extends Screen {
      @Shadow
      @Final
      private Map<AdvancementHolder, AdvancementTab> tabs;

      private Buttons(Component title) {
         super(title);
      }

      @Inject(method = "init", at = @At("TAIL"))
      private void neobridge$buttons(CallbackInfo ci) {
         AdvancementPages.last = Math.max(0, this.tabs.size() - 1) / AdvancementPages.PER_PAGE;
         AdvancementPages.current = Math.min(AdvancementPages.current, AdvancementPages.last);
         if (AdvancementPages.last > 0) {
            int left = (this.width - 252) / 2;
            int top = (this.height - 140) / 2;
            this.addRenderableWidget(Button.builder(Component.literal("<"), b -> AdvancementPages.turn(-1)).pos(left, top - 50).size(20, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal(">"), b -> AdvancementPages.turn(1)).pos(left + 232, top - 50).size(20, 20).build());
         }
      }

      @Inject(method = "render", at = @At("TAIL"))
      private void neobridge$number(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
         if (AdvancementPages.last > 0) {
            String text = (AdvancementPages.current + 1) + " / " + (AdvancementPages.last + 1);
            graphics.drawString(this.font, text, (this.width - this.font.width(text)) / 2, (this.height - 140) / 2 - 44, -1);
         }
      }
   }

   @Mixin(LanguageManager.class)
   public abstract static class Language {
      @Shadow
      private String currentCode;

      public Locale getJavaLocale() {
         String[] parts = this.currentCode.split("_", 2);
         return parts.length == 1 ? Locale.of(parts[0]) : Locale.of(parts[0], parts[1]);
      }
   }
}
