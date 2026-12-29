package dev.neobridge.mixin.client;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import dev.neobridge.compat.client.HudHeights;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.neobridge.compat.RarityExt;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.extensions.IAbstractWidgetExtension;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** HUD e ecras em que o NeoForge pergunta aos mods e a vanilla nao. */
public final class HudHookMixins {
   private HudHookMixins() {
   }
   /** IClientMobEffectExtensions no painel de efeitos ao lado do inventario. */
   @Mixin(EffectsInInventory.class)
   public abstract static class InventoryEffects {
      @Shadow
      @Final
      private AbstractContainerScreen<?> screen;

      @ModifyExpressionValue(method = "renderEffects", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Ordering;sortedCopy(Ljava/lang/Iterable;)Ljava/util/List;", remap = false))
      private List<MobEffectInstance> neobridge$visible(List<MobEffectInstance> effects) {
         return effects.stream().filter(effect -> IClientMobEffectExtensions.of(effect).isVisibleInInventory(effect)).toList();
      }

      @ModifyExpressionValue(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;", remap = false))
      private List<Component> neobridge$tooltip(List<Component> lines, @Local(ordinal = 0) MobEffectInstance effect) {
         return ClientHooks.getEffectTooltip(this.screen, effect, lines);
      }

      @WrapOperation(method = "renderIcons", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffectInstance;getEffect()Lnet/minecraft/core/Holder;"))
      private Holder<MobEffect> neobridge$current(MobEffectInstance instance, Operation<Holder<MobEffect>> original, @Share("effect") LocalRef<MobEffectInstance> effect) {
         effect.set(instance);
         return original.call(instance);
      }

      @WrapOperation(
         method = "renderIcons",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;IIII)V")
      )
      private void neobridge$icon(
         GuiGraphics graphics, Function<ResourceLocation, RenderType> type, TextureAtlasSprite sprite, int x, int y, int width, int height, Operation<Void> original,
         @Share("effect") LocalRef<MobEffectInstance> effect
      ) {
         if (!IClientMobEffectExtensions.of(effect.get()).renderInventoryIcon(effect.get(), this.screen, graphics, x, y - 7, 0)) {
            original.call(graphics, type, sprite, x, y, width, height);
         }
      }

      @WrapOperation(
         method = "renderLabels",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I")
      )
      private int neobridge$label(
         GuiGraphics graphics, Font font, Component text, int x, int y, int color, Operation<Integer> original, @Local(ordinal = 0) MobEffectInstance effect,
         @Share("own") LocalRef<MobEffectInstance> asked, @Share("drawn") LocalBooleanRef drawn
      ) {
         // o nome e a duracao sao duas chamadas; ao mod pergunta-se uma vez por efeito
         if (asked.get() != effect) {
            asked.set(effect);
            drawn.set(IClientMobEffectExtensions.of(effect).renderInventoryText(effect, this.screen, graphics, x - 28, y - 6, 0));
         }

         return drawn.get() ? 0 : original.call(graphics, font, text, x, y, color);
      }
   }

   @Mixin(Gui.class)
   public abstract static class Hud {
      @Shadow
      private ItemStack lastToolHighlight;
      @Shadow
      @Final
      private Minecraft minecraft;
      @Shadow
      @Final
      private ChatComponent chat;

      @ModifyExpressionValue(method = "renderEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;"))
      private Collection<MobEffectInstance> neobridge$visible(Collection<MobEffectInstance> effects) {
         return effects.stream().filter(effect -> IClientMobEffectExtensions.of(effect).isVisibleInGui(effect)).toList();
      }

      @WrapWithCondition(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", remap = false))
      private boolean neobridge$icon(
         List<Runnable> icons, Object icon, @Local(argsOnly = true) GuiGraphics graphics, @Local(ordinal = 0) MobEffectInstance effect, @Local(ordinal = 2) int x,
         @Local(ordinal = 3) int y, @Local(ordinal = 0) float alpha
      ) {
         return !IClientMobEffectExtensions.of(effect).renderGuiIcon(effect, (Gui)(Object)this, graphics, x, y, 0.0F, alpha);
      }

      /** IClientItemExtensions.renderFirstPersonOverlay: capacetes com viseira propria. */
      @Inject(method = "renderCameraOverlays", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getTicksFrozen()I", ordinal = 0))
      private void neobridge$visor(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
         if (this.minecraft.options.getCameraType().isFirstPerson() && !this.minecraft.player.isScoping()) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
               ItemStack stack = this.minecraft.player.getItemBySlot(slot);
               Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
               if (equippable != null && equippable.slot() == slot) {
                  IClientItemExtensions.of(stack).renderFirstPersonOverlay(stack, slot, this.minecraft.player, graphics, delta);
               }
            }
         }
      }

      // as duas linhas de texto sobem quando ha mais barras do que as da vanilla
      @ModifyExpressionValue(method = "renderOverlayMessage", at = @At(value = "CONSTANT", args = "intValue=68"))
      private int neobridge$messageHeight(int height) {
         return Math.max(this.neobridge$barHeight() + 9, height);
      }

      @ModifyExpressionValue(method = "renderSelectedItemName", at = @At(value = "CONSTANT", args = "intValue=59"))
      private int neobridge$nameHeight(int height) {
         return Math.max(this.neobridge$barHeight(), height);
      }

      @Unique
      private int neobridge$barHeight() {
         HudHeights heights = (HudHeights)this;
         return Math.max(heights.neobridge$leftHeight(), heights.neobridge$rightHeight());
      }

      /** IItemExtension.getHighlightTip e a fonte propria do item. */
      @WrapOperation(
         method = "renderSelectedItemName",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawStringWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)I")
      )
      private int neobridge$highlight(GuiGraphics graphics, Font font, Component name, int x, int y, int width, int color, Operation<Integer> original) {
         Component tip = ((IItemStackExtension)(Object)this.lastToolHighlight).getHighlightTip(name);
         Font own = IClientItemExtensions.of(this.lastToolHighlight).getFont(this.lastToolHighlight, IClientItemExtensions.FontContext.SELECTED_ITEM_NAME);
         Font used = own != null ? own : font;
         return original.call(graphics, used, tip, (graphics.guiWidth() - used.width(tip)) / 2, y, font.width(tip), color);
      }

      @WrapOperation(method = "renderSelectedItemName", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/MutableComponent;withStyle(Lnet/minecraft/ChatFormatting;)Lnet/minecraft/network/chat/MutableComponent;", ordinal = 0))
      private MutableComponent neobridge$rarity(MutableComponent name, ChatFormatting color, Operation<MutableComponent> original) {
         return name.withStyle(((RarityExt)(Object)this.lastToolHighlight.getRarity()).getStyleModifier());
      }

      @ModifyExpressionValue(method = "tick()V", at = @At(value = "INVOKE", target = "equals(Ljava/lang/Object;)Z", remap = false))
      private boolean neobridge$sameTip(boolean same, @Local ItemStack stack) {
         return same && ((IItemStackExtension)(Object)stack).getHighlightTip(stack.getHoverName())
            .equals(((IItemStackExtension)(Object)this.lastToolHighlight).getHighlightTip(this.lastToolHighlight.getHoverName()));
      }

      /** CustomizeGuiOverlayEvent.Chat: 40 e a margem de baixo que o ChatComponent ja desconta. */
      @WrapOperation(method = "renderChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V"))
      private void neobridge$chat(
         ChatComponent chat, GuiGraphics graphics, int ticks, int mouseX, int mouseY, boolean focused, Operation<Void> original, @Local(argsOnly = true) DeltaTracker delta
      ) {
         CustomizeGuiOverlayEvent.Chat event = NeoForge.EVENT_BUS.post(new CustomizeGuiOverlayEvent.Chat(this.minecraft.getWindow(), graphics, delta, 0, graphics.guiHeight() - 40));
         graphics.pose().pushPose();
         graphics.pose().translate(event.getPosX(), (event.getPosY() - graphics.guiHeight() + 40) / chat.getScale(), 0.0);
         original.call(chat, graphics, ticks, mouseX, mouseY, focused);
         graphics.pose().popPose();
      }
   }

   @Mixin(AbstractWidget.class)
   public abstract static class Clicks {
      @WrapOperation(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractWidget;onClick(DD)V"))
      private void neobridge$button(AbstractWidget widget, double x, double y, Operation<Void> original, @Local(argsOnly = true) int button) {
         ((IAbstractWidgetExtension)widget).onClick(x, y, button);
      }
   }
}
