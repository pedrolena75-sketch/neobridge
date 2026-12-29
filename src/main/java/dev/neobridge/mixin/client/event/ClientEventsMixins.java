package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.compat.client.ModelExt;
import dev.neobridge.compat.client.TooltipStackHolder;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.BossEvent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.ForgeDebugTextEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Eventos do cliente que a Fabric API nao tem, disparados nos mesmos sitios em que o NeoForge os dispara. */
public final class ClientEventsMixins {
   private static final String DRAW_TOOLTIP =
      "renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/ResourceLocation;)V";
   private static final String RENDER_ARMOR =
      "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/resources/ResourceLocation;)V";

   private ClientEventsMixins() {
   }

   @Mixin(MouseHandler.class)
   public abstract static class Drag {
      @WrapOperation(method = "handleAccumulatedMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseDragged(DDIDD)Z"))
      private boolean neobridge$drag(Screen screen, double x, double y, int button, double dragX, double dragY, Operation<Boolean> original) {
         if (ClientHooks.onScreenMouseDragPre(screen, x, y, button, dragX, dragY) || original.call(screen, x, y, button, dragX, dragY)) {
            return true;
         }

         ClientHooks.onScreenMouseDragPost(screen, x, y, button, dragX, dragY);
         return false;
      }
   }

   @Mixin(KeyboardHandler.class)
   public abstract static class Typing {
      @WrapOperation(method = "charTyped", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;charTyped(CI)Z"))
      private boolean neobridge$typed(Screen screen, char codePoint, int modifiers, Operation<Boolean> original) {
         if (ClientHooks.onScreenCharTypedPre(screen, codePoint, modifiers) || original.call(screen, codePoint, modifiers)) {
            return true;
         }

         ClientHooks.onScreenCharTypedPost(screen, codePoint, modifiers);
         return false;
      }
   }

   @Mixin(ClientPacketListener.class)
   public abstract static class SendChat {
      @WrapMethod(method = "sendChat")
      private void neobridge$sendChat(String message, Operation<Void> original) {
         String changed = ClientHooks.onClientSendMessage(message);
         if (!changed.isEmpty()) {
            original.call(changed);
         }
      }
   }

   @Mixin(ChatListener.class)
   public abstract static class ReceiveChat {
      @WrapMethod(method = "handleSystemMessage")
      private void neobridge$system(Component message, boolean overlay, Operation<Void> original) {
         Component changed = ClientHooks.onClientSystemChat(message, overlay);
         if (changed != null) {
            original.call(changed, overlay);
         }
      }

      @WrapMethod(method = "handleDisguisedChatMessage")
      private void neobridge$disguised(Component message, ChatType.Bound bound, Operation<Void> original) {
         // o evento leva a mensagem ja decorada, como no NeoForge; se um mod a muda, passa a sair como mensagem de sistema
         Component decorated = bound.decorate(message);
         Component changed = ClientHooks.onClientChat(bound, decorated, Util.NIL_UUID);
         if (changed == decorated) {
            original.call(message, bound);
         } else if (changed != null) {
            Minecraft.getInstance().gui.getChat().addMessage(changed);
         }
      }

      @WrapOperation(
         method = "showMessageToPlayer",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V"
         )
      )
      private void neobridge$player(
         ChatComponent chat, Component message, MessageSignature signature, GuiMessageTag tag, Operation<Void> original,
         @Local(argsOnly = true) ChatType.Bound bound, @Local(argsOnly = true) PlayerChatMessage chatMessage, @Share("canceled") LocalBooleanRef canceled
      ) {
         Component changed = ClientHooks.onClientPlayerChat(bound, message, chatMessage, chatMessage.sender());
         if (changed == null) {
            canceled.set(true);
         } else {
            original.call(chat, changed, signature, tag);
         }
      }

      @WrapOperation(
         method = "showMessageToPlayer",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/chat/ChatListener;narrateChatMessage(Lnet/minecraft/network/chat/ChatType$Bound;Lnet/minecraft/network/chat/Component;)V"
         )
      )
      private void neobridge$narrate(ChatListener self, ChatType.Bound bound, Component message, Operation<Void> original, @Share("canceled") LocalBooleanRef canceled) {
         if (!canceled.get()) {
            original.call(self, bound, message);
         }
      }
   }

   @Mixin(BossHealthOverlay.class)
   public abstract static class BossBars {
      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/BossHealthOverlay;drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V")
      )
      private void neobridge$bar(
         BossHealthOverlay self, GuiGraphics graphics, int x, int y, BossEvent boss, Operation<Void> original,
         @Share("event") LocalRef<CustomizeGuiOverlayEvent.BossEventProgress> shared
      ) {
         Minecraft minecraft = Minecraft.getInstance();
         var event = ClientHooks.onCustomizeBossEventProgress(graphics, minecraft.getWindow(), (LerpingBossEvent)boss, x, y, 10 + minecraft.font.lineHeight);
         shared.set(event);
         if (!event.isCanceled()) {
            original.call(self, graphics, x, y, boss);
         }
      }

      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I")
      )
      private int neobridge$name(
         GuiGraphics graphics, Font font, Component name, int x, int y, int color, Operation<Integer> original,
         @Share("event") LocalRef<CustomizeGuiOverlayEvent.BossEventProgress> shared, @Local(ordinal = 1) LocalIntRef nextY
      ) {
         // a vanilla soma 19 logo a seguir
         nextY.set(nextY.get() + shared.get().getIncrement() - 19);
         return shared.get().isCanceled() ? 0 : original.call(graphics, font, name, x, y, color);
      }
   }

   @Mixin(DebugScreenOverlay.class)
   public abstract static class DebugText {
      @Shadow
      @Final
      private Minecraft minecraft;
      @Unique
      private List<String> neobridge$left;
      @Unique
      private List<String> neobridge$lines;

      @Shadow
      protected abstract List<String> getGameInformation();

      @Shadow
      protected abstract List<String> getSystemInformation();

      // no NeoForge o texto de cada lado sai destes dois, e ha mods que entram neles (o BetterF3)
      protected List<String> collectGameInformationText() {
         return this.neobridge$lines == null ? this.getGameInformation() : this.neobridge$lines;
      }

      protected List<String> collectSystemInformationText() {
         return this.neobridge$lines == null ? this.getSystemInformation() : this.neobridge$lines;
      }

      @WrapOperation(
         method = "drawGameInformation",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;renderLines(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;Z)V")
      )
      private void neobridge$left(DebugScreenOverlay self, GuiGraphics graphics, List<String> lines, boolean left, Operation<Void> original) {
         // o evento leva os dois lados: este espera pelo outro, que a vanilla desenha logo a seguir
         this.neobridge$lines = lines;
         this.neobridge$left = this.collectGameInformationText();
         this.neobridge$lines = null;
      }

      @WrapOperation(
         method = "drawSystemInformation",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;renderLines(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;Z)V")
      )
      private void neobridge$right(DebugScreenOverlay self, GuiGraphics graphics, List<String> lines, boolean left, Operation<Void> original) {
         this.neobridge$lines = lines;
         lines = this.collectSystemInformationText();
         this.neobridge$lines = null;
         List<String> leftLines = this.neobridge$left == null ? new java.util.ArrayList<>() : this.neobridge$left;
         this.neobridge$left = null;
         DeltaTracker delta = this.minecraft.getDeltaTracker();
         NeoForge.EVENT_BUS.post(new CustomizeGuiOverlayEvent.DebugText(this.minecraft.getWindow(), graphics, delta, leftLines, lines));
         NeoForge.EVENT_BUS.post(new ForgeDebugTextEvent(this.minecraft.getWindow(), graphics, delta, leftLines, ForgeDebugTextEvent.Side.Left));
         NeoForge.EVENT_BUS.post(new ForgeDebugTextEvent(this.minecraft.getWindow(), graphics, delta, lines, ForgeDebugTextEvent.Side.Right));
         original.call(self, graphics, leftLines, true);
         original.call(self, graphics, lines, false);
      }
   }

   @Mixin(EffectsInInventory.class)
   public abstract static class InventoryEffects {
      @Shadow
      @Final
      private AbstractContainerScreen<?> screen;

      @Inject(method = "renderEffects", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Ordering;natural()Lcom/google/common/collect/Ordering;", remap = false), cancellable = true)
      private void neobridge$effects(
         GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci, @Local(ordinal = 2) LocalIntRef x, @Local(ordinal = 3) int available, @Local LocalBooleanRef wide
      ) {
         ScreenEvent.RenderInventoryMobEffects event = ClientHooks.onScreenPotionSize(this.screen, available, !wide.get(), x.get());
         if (event.isCanceled()) {
            ci.cancel();
         } else {
            wide.set(!event.isCompact());
            x.set(event.getHorizontalOffset());
         }
      }
   }

   @Mixin(GuiGraphics.class)
   public abstract static class Tooltips implements TooltipStackHolder {
      // com o nome do NeoForge: ha mods que lhe chegam por reflexao (o Iceberg)
      private ItemStack tooltipStack = ItemStack.EMPTY;

      @Override
      public ItemStack neobridge$tooltipStack() {
         return this.tooltipStack;
      }

      @Override
      public void neobridge$setTooltipStack(ItemStack stack) {
         this.tooltipStack = stack;
      }

      @WrapMethod(method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V")
      private void neobridge$itemTooltip(Font font, ItemStack stack, int x, int y, Operation<Void> original) {
         ModelExt.withTooltipStack((GuiGraphics)(Object)this, stack, () -> original.call(font, stack, x, y));
      }

      @ModifyArg(
         method = DRAW_TOOLTIP,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltipInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/ResourceLocation;)V"
         ),
         index = 1
      )
      private List<ClientTooltipComponent> neobridge$components(
         List<ClientTooltipComponent> vanilla,
         @Local(argsOnly = true) Font font, @Local(argsOnly = true) List<Component> lines, @Local(argsOnly = true) Optional<TooltipComponent> image, @Local(argsOnly = true, ordinal = 0) int x
      ) {
         GuiGraphics self = (GuiGraphics)(Object)this;
         return ClientHooks.gatherTooltipComponents(this.tooltipStack, lines, image, x, self.guiWidth(), self.guiHeight(), font);
      }

      @WrapMethod(method = "renderTooltipInternal")
      private void neobridge$pre(
         Font font, List<ClientTooltipComponent> components, int x, int y, ClientTooltipPositioner positioner, ResourceLocation texture, Operation<Void> original
      ) {
         if (!components.isEmpty()) {
            GuiGraphics self = (GuiGraphics)(Object)this;
            var event = ClientHooks.onRenderTooltipPre(this.tooltipStack, self, x, y, self.guiWidth(), self.guiHeight(), components, font, positioner);
            if (!event.isCanceled()) {
               original.call(event.getFont(), components, event.getX(), event.getY(), positioner, texture);
            }
         }
      }

      @WrapOperation(
         method = "renderTooltipInternal",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/tooltip/TooltipRenderUtil;renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIIILnet/minecraft/resources/ResourceLocation;)V"
         )
      )
      private void neobridge$background(
         GuiGraphics graphics, int x, int y, int width, int height, int z, ResourceLocation texture, Operation<Void> original,
         @Local(argsOnly = true) Font font, @Local(argsOnly = true) List<ClientTooltipComponent> components
      ) {
         var event = ClientHooks.onRenderTooltipTexture(this.tooltipStack, graphics, x, y, font, components, texture);
         original.call(graphics, x, y, width, height, z, event.getTexture());
      }
   }

   @Mixin(AbstractContainerScreen.class)
   public abstract static class ContainerTooltip {
      @WrapOperation(
         method = "renderTooltip",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/ResourceLocation;)V"
         )
      )
      private void neobridge$stack(
         GuiGraphics graphics, Font font, List<Component> lines, Optional<TooltipComponent> image, int x, int y, ResourceLocation texture, Operation<Void> original, @Local ItemStack stack
      ) {
         ModelExt.slotTooltip = () -> ModelExt.withTooltipStack(graphics, stack, () -> original.call(graphics, font, lines, image, x, y, texture));
         this.neobridge$slotTooltip(graphics, font, lines, image, stack, x, y, texture);
      }

      /** No NeoForge esta chamada leva o item; os mods que a trocam (ShulkerBoxTooltip) injetam aqui (ver MixinTargets). */
      @Unique
      private void neobridge$slotTooltip(
         GuiGraphics graphics, Font font, List<Component> lines, Optional<TooltipComponent> image, ItemStack stack, int x, int y, ResourceLocation texture
      ) {
         ModelExt.slotTooltip(graphics, font, lines, image, stack, x, y, texture);
      }
   }

   /** Modelo, textura e cor das armaduras dos mods (IClientItemExtensions). */
   @Mixin(EquipmentLayerRenderer.class)
   public abstract static class Armor {
      @ModifyVariable(method = RENDER_ARMOR, at = @At("HEAD"), argsOnly = true)
      private Model neobridge$model(Model model, @Local(argsOnly = true) EquipmentClientInfo.LayerType type, @Local(argsOnly = true) ItemStack stack) {
         return IClientItemExtensions.of(stack).getGenericArmorModel(stack, type, model);
      }

      @WrapOperation(
         method = RENDER_ARMOR,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;getColorForLayer(Lnet/minecraft/client/resources/model/EquipmentClientInfo$Layer;I)I"
         )
      )
      private int neobridge$color(
         EquipmentClientInfo.Layer layer, int dye, Operation<Integer> original, @Local(argsOnly = true) ItemStack stack, @Share("index") LocalIntRef index
      ) {
         IClientItemExtensions extensions = IClientItemExtensions.of(stack);
         int current = index.get();
         index.set(current + 1);
         return extensions == IClientItemExtensions.DEFAULT
            ? original.call(layer, dye)
            : extensions.getArmorLayerTintColor(stack, layer, current, extensions.getDefaultDyeColor(stack));
      }

      @WrapOperation(
         method = RENDER_ARMOR,
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderType;armorCutoutNoCull(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;"
         )
      )
      private RenderType neobridge$texture(
         ResourceLocation texture, Operation<RenderType> original,
         @Local(argsOnly = true) ItemStack stack, @Local(argsOnly = true) EquipmentClientInfo.LayerType type, @Local EquipmentClientInfo.Layer layer
      ) {
         return original.call(ClientHooks.getArmorTexture(stack, type, layer, texture));
      }
   }
}
