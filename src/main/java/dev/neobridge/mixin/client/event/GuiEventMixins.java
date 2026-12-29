package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.client.TooltipContext;
import dev.neobridge.client.TooltipGather;
import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tooltips, barras de boss e texto do F3. */
public final class GuiEventMixins {
   private GuiEventMixins() {
   }

   @Mixin(GuiGraphics.class)
   public abstract static class Tooltip {
      @WrapMethod(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V")
      private void neobridge$owner(Font font, ItemStack stack, int x, int y, Operation<Void> original) {
         TooltipContext.with(stack, () -> original.call(font, stack, x, y));
      }

      @WrapMethod(method = "renderTooltipInternal")
      private void neobridge$tooltip(
         Font font, List<ClientTooltipComponent> components, int x, int y, ClientTooltipPositioner positioner, Operation<Void> original
      ) {
         if (components.isEmpty()) {
            return;
         }

         GuiGraphics self = (GuiGraphics)(Object)this;
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(RenderTooltipEvent.Pre.class)) {
            RenderTooltipEvent.Pre event = ClientHooks.onRenderTooltipPre(
               TooltipContext.stack(), self, x, y, self.guiWidth(), self.guiHeight(), components, font, positioner
            );
            if (event.isCanceled()) {
               return;
            }

            neobridge$draw(event.getFont(), components, event.getX(), event.getY(), positioner, original);
         } else {
            neobridge$draw(font, components, x, y, positioner, original);
         }
      }

      @WrapOperation(
         method = "renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;II)V",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltipInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;)V"
         )
      )
      private void neobridge$gather(
         GuiGraphics self, Font font, List<ClientTooltipComponent> components, int x, int y, ClientTooltipPositioner positioner, Operation<Void> original,
         @Local(argsOnly = true) List<Component> text, @Local(argsOnly = true) Optional<TooltipComponent> image
      ) {
         List<ClientTooltipComponent> gathered = TooltipGather.gather(TooltipContext.stack(), text, image, x, self.guiWidth(), self.guiHeight(), font);
         original.call(self, font, gathered == null ? components : gathered, x, y, positioner);
      }

      @WrapOperation(
         method = "renderComponentTooltip",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V")
      )
      private void neobridge$gatherText(
         GuiGraphics self, Font font, List<?> lines, int x, int y, Operation<Void> original, @Local(argsOnly = true) List<Component> text
      ) {
         self.renderTooltip(font, text, Optional.empty(), x, y);
      }

      @Unique
      private static void neobridge$draw(
         Font font, List<ClientTooltipComponent> components, int x, int y, ClientTooltipPositioner positioner, Operation<Void> original
      ) {
         TooltipContext.draw(font, components, x, y, () -> original.call(font, components, x, y, positioner));
      }
   }

   @Mixin(AbstractContainerScreen.class)
   public abstract static class SlotTooltip {
      @Shadow
      protected Slot hoveredSlot;

      @WrapMethod(method = "renderTooltip")
      private void neobridge$owner(GuiGraphics graphics, int x, int y, Operation<Void> original) {
         TooltipContext.with(this.hoveredSlot == null ? ItemStack.EMPTY : this.hoveredSlot.getItem(), () -> original.call(graphics, x, y));
      }
   }

   @Mixin(TooltipRenderUtil.class)
   public abstract static class TooltipColors {
      @Inject(method = "renderTooltipBackground", at = @At("HEAD"), cancellable = true)
      private static void neobridge$colors(GuiGraphics graphics, int x, int y, int width, int height, int z, CallbackInfo ci) {
         if (TooltipContext.drawBackground(graphics, x, y, width, height, z)) {
            ci.cancel();
         }
      }
   }

   @Mixin(BossHealthOverlay.class)
   public abstract static class BossBar {
      @WrapOperation(
         method = "render",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/BossHealthOverlay;drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V"
         )
      )
      private void neobridge$bar(
         BossHealthOverlay self,
         GuiGraphics graphics,
         int x,
         int y,
         BossEvent boss,
         Operation<Void> original,
         @Share("barra") LocalRef<CustomizeGuiOverlayEvent.BossEventProgress> event
      ) {
         event.set(null);
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(CustomizeGuiOverlayEvent.BossEventProgress.class) && boss instanceof LerpingBossEvent lerping) {
            Minecraft mc = Minecraft.getInstance();
            event.set(
               NeoForge.EVENT_BUS
                  .post(new CustomizeGuiOverlayEvent.BossEventProgress(mc.getWindow(), graphics, mc.getTimer(), lerping, x, y, 10 + mc.font.lineHeight))
            );
            if (event.get().isCanceled()) {
               return;
            }
         }

         original.call(self, graphics, x, y, boss);
      }

      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I")
      )
      private int neobridge$name(
         GuiGraphics graphics,
         Font font,
         Component name,
         int x,
         int y,
         int color,
         Operation<Integer> original,
         @Share("barra") LocalRef<CustomizeGuiOverlayEvent.BossEventProgress> event
      ) {
         return event.get() != null && event.get().isCanceled() ? 0 : original.call(graphics, font, name, x, y, color);
      }

      /** O vanilla desce 10 + 9 pixeis por barra; o 9 (altura da letra) soma-se a seguir a este. */
      @ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "intValue=10"))
      private int neobridge$increment(int ten, @Share("barra") LocalRef<CustomizeGuiOverlayEvent.BossEventProgress> event) {
         return event.get() == null ? ten : event.get().getIncrement() - 9;
      }
   }

   @Mixin(DebugScreenOverlay.class)
   public abstract static class DebugLines {
      /** A coluna da direita que os mods ja viram, a espera de ser desenhada. */
      @Unique
      private List<String> neobridge$right;

      @Shadow
      protected abstract List<String> getSystemInformation();

      @WrapOperation(
         method = "drawGameInformation",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;renderLines(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;Z)V"
         )
      )
      private void neobridge$left(DebugScreenOverlay self, GuiGraphics graphics, List<String> lines, boolean leftSide, Operation<Void> original) {
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(CustomizeGuiOverlayEvent.DebugText.class)) {
            Minecraft mc = Minecraft.getInstance();
            ArrayList<String> left = new ArrayList<>(lines);
            ArrayList<String> right = new ArrayList<>(this.getSystemInformation());
            NeoForge.EVENT_BUS.post(new CustomizeGuiOverlayEvent.DebugText(mc.getWindow(), graphics, mc.getTimer(), left, right));
            this.neobridge$right = right;
            lines = left;
         }

         original.call(self, graphics, lines, leftSide);
      }

      @WrapOperation(
         method = "drawSystemInformation",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;getSystemInformation()Ljava/util/List;")
      )
      private List<String> neobridge$rightLines(DebugScreenOverlay self, Operation<List<String>> original) {
         List<String> right = this.neobridge$right;
         this.neobridge$right = null;
         return right != null ? right : original.call(self);
      }
   }
}
