package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import dev.neobridge.client.ScreenHooks;
import dev.neobridge.event.BridgeEventBus;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tudo o que e ScreenEvent, menos o abrir e o fechar (MinecraftEventsMixin). */
public final class ScreenEventMixins {
   private ScreenEventMixins() {
   }

   @Mixin(Screen.class)
   public abstract static class Drawn {
      @Shadow
      @Final
      private List<GuiEventListener> children;
      @Shadow
      @Final
      private List<NarratableEntry> narratables;
      @Shadow
      @Final
      public List<Renderable> renderables;

      /** Um Init.Pre cancelado deixa o ecra sem os botoes dele. */
      @WrapOperation(method = {"init(Lnet/minecraft/client/Minecraft;II)V", "rebuildWidgets"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;init()V"))
      private void neobridge$init(Screen self, Operation<Void> original) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (!bus.hasListeners(ScreenEvent.Init.Pre.class)
            || !bus.post(new ScreenEvent.Init.Pre(self, this.children, this.neobridge$add(), this.neobridge$remove())).isCanceled()) {
            original.call(self);
         }

         if (bus.hasListeners(ScreenEvent.Init.Post.class)) {
            bus.post(new ScreenEvent.Init.Post(self, this.children, this.neobridge$add(), this.neobridge$remove()));
         }
      }

      @Unique
      private Consumer<GuiEventListener> neobridge$add() {
         return widget -> {
            if (widget instanceof Renderable renderable) {
               this.renderables.add(renderable);
            }

            if (widget instanceof NarratableEntry narratable) {
               this.narratables.add(narratable);
            }

            this.children.add(widget);
         };
      }

      @Unique
      private Consumer<GuiEventListener> neobridge$remove() {
         return widget -> {
            this.renderables.remove(widget);
            this.narratables.remove(widget);
            this.children.remove(widget);
         };
      }

      @WrapMethod(method = "renderWithTooltip")
      private void neobridge$render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, Operation<Void> original) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         Screen self = (Screen)(Object)this;
         if (!bus.hasListeners(ScreenEvent.Render.Pre.class)
            || !bus.post(new ScreenEvent.Render.Pre(self, graphics, mouseX, mouseY, partialTick)).isCanceled()) {
            original.call(graphics, mouseX, mouseY, partialTick);
         }

         if (bus.hasListeners(ScreenEvent.Render.Post.class)) {
            bus.post(new ScreenEvent.Render.Post(self, graphics, mouseX, mouseY, partialTick));
         }
      }

      /** O escurecido dos ecras com slots tambem conta como fundo. */
      @Inject(method = {"renderBackground", "renderTransparentBackground"}, at = @At("TAIL"))
      private void neobridge$background(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(ScreenEvent.BackgroundRendered.class)) {
            bus.post(new ScreenEvent.BackgroundRendered((Screen)(Object)this, graphics));
         }
      }
   }

   @Mixin(MouseHandler.class)
   public abstract static class Mouse {
      @WrapOperation(method = "method_1611", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseClicked(DDI)Z"))
      private static boolean neobridge$pressed(Screen screen, double x, double y, int button, Operation<Boolean> original) {
         return ScreenHooks.mousePressed(screen, x, y, button, () -> original.call(screen, x, y, button));
      }

      @WrapOperation(method = "method_1605", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseReleased(DDI)Z"))
      private static boolean neobridge$released(Screen screen, double x, double y, int button, Operation<Boolean> original) {
         return ScreenHooks.mouseReleased(screen, x, y, button, () -> original.call(screen, x, y, button));
      }

      @WrapOperation(method = "method_55795", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseDragged(DDIDD)Z"))
      private boolean neobridge$dragged(Screen screen, double x, double y, int button, double dragX, double dragY, Operation<Boolean> original) {
         return ScreenHooks.mouseDragged(screen, x, y, button, dragX, dragY, () -> original.call(screen, x, y, button, dragX, dragY));
      }

      @WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"))
      private boolean neobridge$scrolled(Screen screen, double x, double y, double scrollX, double scrollY, Operation<Boolean> original) {
         return ScreenHooks.mouseScrolled(screen, x, y, scrollX, scrollY, () -> original.call(screen, x, y, scrollX, scrollY));
      }
   }

   @Mixin(KeyboardHandler.class)
   public abstract static class Keyboard {
      @WrapOperation(method = "method_1454", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(III)Z"))
      private static boolean neobridge$pressed(Screen screen, int key, int scanCode, int modifiers, Operation<Boolean> original) {
         return ScreenHooks.keyPressed(screen, key, scanCode, modifiers, () -> original.call(screen, key, scanCode, modifiers));
      }

      @WrapOperation(method = "method_1454", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyReleased(III)Z"))
      private static boolean neobridge$released(Screen screen, int key, int scanCode, int modifiers, Operation<Boolean> original) {
         return ScreenHooks.keyReleased(screen, key, scanCode, modifiers, () -> original.call(screen, key, scanCode, modifiers));
      }

      @WrapOperation(
         method = {"method_1458", "method_1473"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/events/GuiEventListener;charTyped(CI)Z")
      )
      private static boolean neobridge$typed(GuiEventListener listener, char codePoint, int modifiers, Operation<Boolean> original) {
         return listener instanceof Screen screen
            ? ScreenHooks.charTyped(screen, codePoint, modifiers, () -> original.call(listener, codePoint, modifiers))
            : original.call(listener, codePoint, modifiers);
      }
   }

   @Mixin(EffectRenderingInventoryScreen.class)
   public abstract static class Effects {
      /** Aqui ja estao decididos o sitio (x), o espaco que sobra e se cabe o nome do efeito. */
      @Inject(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/Collection;size()I", ordinal = 0), cancellable = true)
      private void neobridge$effects(
         GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci,
         @Local(ordinal = 2) LocalIntRef x, @Local(ordinal = 3) int space, @Local LocalBooleanRef wide
      ) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(ScreenEvent.RenderInventoryMobEffects.class)) {
            ScreenEvent.RenderInventoryMobEffects event = bus.post(
               new ScreenEvent.RenderInventoryMobEffects((Screen)(Object)this, space, !wide.get(), x.get())
            );
            if (event.isCanceled()) {
               ci.cancel();
            } else {
               x.set(event.getHorizontalOffset());
               wide.set(!event.isCompact());
            }
         }
      }
   }
}
