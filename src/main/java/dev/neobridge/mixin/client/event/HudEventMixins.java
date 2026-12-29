package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.platform.NativeImage;
import dev.neobridge.event.BridgeEventBus;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.neoforged.neoforge.client.DimensionTransitionScreenManager;
import net.neoforged.neoforge.client.PresetEditorManager;
import net.neoforged.neoforge.client.RecipeBookManager;
import net.neoforged.neoforge.client.event.ClientChatEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.ScreenshotEvent;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerHeartTypeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Chat, avisos do canto, coracoes, ecra de mudanca de dimensao, livro de receitas e botao "Personalizar" do mundo. */
public final class HudEventMixins {
   private HudEventMixins() {
   }

   @Mixin(ClientPacketListener.class)
   public abstract static class Connection {
      @Shadow
      private ClientLevel level;
      @Unique
      private ResourceKey<Level> neobridge$from;

      @WrapMethod(method = "sendChat")
      private void neobridge$send(String message, Operation<Void> original) {
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ClientChatEvent.class)) {
            ClientChatEvent event = NeoForge.EVENT_BUS.post(new ClientChatEvent(message));
            if (event.isCanceled() || event.getMessage().isEmpty()) {
               return;
            }

            message = event.getMessage();
         }

         original.call(message);
      }

      @Inject(method = {"handleLogin", "handleRespawn"}, at = @At("HEAD"))
      private void neobridge$leaving(CallbackInfo ci) {
         this.neobridge$from = this.level == null ? null : this.level.dimension();
      }

      @WrapOperation(
         method = "startWaitingForNewLevel",
         at = @At(value = "NEW", target = "(Ljava/util/function/BooleanSupplier;Lnet/minecraft/client/gui/screens/ReceivingLevelScreen$Reason;)Lnet/minecraft/client/gui/screens/ReceivingLevelScreen;")
      )
      private ReceivingLevelScreen neobridge$screen(
         BooleanSupplier received, ReceivingLevelScreen.Reason reason, Operation<ReceivingLevelScreen> original, @Local(argsOnly = true) ClientLevel to
      ) {
         DimensionTransitionScreenManager.ReceivingLevelScreenFactory factory = DimensionTransitionScreenManager.neobridge$find(to.dimension(), this.neobridge$from);
         return factory == null ? original.call(received, reason) : factory.create(received, reason);
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class ChangeLevel {
      @Shadow
      public ClientLevel level;

      @WrapOperation(
         method = "setLevel",
         at = @At(value = "NEW", target = "(Ljava/util/function/BooleanSupplier;Lnet/minecraft/client/gui/screens/ReceivingLevelScreen$Reason;)Lnet/minecraft/client/gui/screens/ReceivingLevelScreen;")
      )
      private ReceivingLevelScreen neobridge$screen(
         BooleanSupplier received, ReceivingLevelScreen.Reason reason, Operation<ReceivingLevelScreen> original, @Local(argsOnly = true) ClientLevel to
      ) {
         DimensionTransitionScreenManager.ReceivingLevelScreenFactory factory = DimensionTransitionScreenManager.neobridge$find(
            to.dimension(), this.level == null ? null : this.level.dimension()
         );
         return factory == null ? original.call(received, reason) : factory.create(received, reason);
      }
   }

   @Mixin(ChatListener.class)
   public abstract static class Received {
      @WrapOperation(
         method = "showMessageToPlayer",
         at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V"
         )
      )
      private void neobridge$player(
         ChatComponent chat, Component text, MessageSignature signature, GuiMessageTag tag, Operation<Void> original,
         @Local(argsOnly = true) ChatType.Bound type, @Local(argsOnly = true) PlayerChatMessage message, @Cancellable CallbackInfoReturnable<Boolean> cir
      ) {
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ClientChatReceivedEvent.Player.class)) {
            ClientChatReceivedEvent.Player event = NeoForge.EVENT_BUS.post(new ClientChatReceivedEvent.Player(type, text, message, message.sender()));
            if (event.isCanceled()) {
               cir.setReturnValue(false);
               return;
            }

            text = event.getMessage();
         }

         original.call(chat, text, signature, tag);
      }

      /** Mensagens com ar de jogador mas sem jogador (o /say da consola, por exemplo). */
      @WrapOperation(
         method = "method_45745",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;addMessage(Lnet/minecraft/network/chat/Component;)V")
      )
      private void neobridge$disguised(
         ChatComponent chat, Component text, Operation<Void> original, @Local(argsOnly = true) ChatType.Bound type, @Cancellable CallbackInfoReturnable<Boolean> cir
      ) {
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ClientChatReceivedEvent.class)) {
            ClientChatReceivedEvent event = NeoForge.EVENT_BUS.post(new ClientChatReceivedEvent(type, text, Util.NIL_UUID));
            if (event.isCanceled()) {
               cir.setReturnValue(false);
               return;
            }

            text = event.getMessage();
         }

         original.call(chat, text);
      }

      @WrapMethod(method = "handleSystemMessage")
      private void neobridge$system(Component message, boolean overlay, Operation<Void> original) {
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ClientChatReceivedEvent.System.class)) {
            ClientChatReceivedEvent.System event = NeoForge.EVENT_BUS.post(new ClientChatReceivedEvent.System(message, overlay));
            if (event.isCanceled()) {
               return;
            }

            message = event.getMessage();
         }

         original.call(message, overlay);
      }
   }

   @Mixin(ToastComponent.class)
   public abstract static class Toasts {
      @Inject(method = "addToast", at = @At("HEAD"), cancellable = true)
      private void neobridge$toast(Toast toast, CallbackInfo ci) {
         if (((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ToastAddEvent.class) && NeoForge.EVENT_BUS.post(new ToastAddEvent(toast)).isCanceled()) {
            ci.cancel();
         }
      }
   }

   @Mixin(Gui.class)
   public abstract static class Hud {
      @ModifyExpressionValue(
         method = "renderHearts",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui$HeartType;forPlayer(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/client/gui/Gui$HeartType;")
      )
      private Gui.HeartType neobridge$hearts(Gui.HeartType type, @Local(argsOnly = true) Player player) {
         return ((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(PlayerHeartTypeEvent.class)
            ? NeoForge.EVENT_BUS.post(new PlayerHeartTypeEvent(player, type)).getType()
            : type;
      }

      @WrapMethod(method = "renderChat")
      private void neobridge$chat(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         if (!((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(CustomizeGuiOverlayEvent.Chat.class)) {
            original.call(graphics, delta);
            return;
         }

         int y = graphics.guiHeight() - 48;
         CustomizeGuiOverlayEvent.Chat event = NeoForge.EVENT_BUS
            .post(new CustomizeGuiOverlayEvent.Chat(Minecraft.getInstance().getWindow(), graphics, delta, 0, y));
         graphics.pose().pushPose();
         graphics.pose().translate(event.getPosX(), event.getPosY() - y, 0.0F);
         original.call(graphics, delta);
         graphics.pose().popPose();
      }
   }

   @Mixin(Screenshot.class)
   public abstract static class Photo {
      @Inject(
         method = "_grab",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;ioPool()Ljava/util/concurrent/ExecutorService;"),
         cancellable = true
      )
      private static void neobridge$photo(
         CallbackInfo ci, @Local NativeImage image, @Local(ordinal = 2) LocalRef<File> file, @Local(argsOnly = true) LocalRef<Consumer<Component>> message
      ) {
         if (!((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(ScreenshotEvent.class)) {
            return;
         }

         ScreenshotEvent event = NeoForge.EVENT_BUS.post(new ScreenshotEvent(image, file.get()));
         Consumer<Component> chat = message.get();
         if (event.isCanceled()) {
            image.close();
            chat.accept(event.getCancelMessage());
            ci.cancel();
            return;
         }

         file.set(event.getScreenshotFile());
         if (event.getResultMessage() != null) {
            message.set(ignored -> chat.accept(event.getResultMessage()));
         }
      }
   }

   @Mixin(RecipeBookCategories.class)
   public abstract static class BookTabs {
      @Inject(method = "getCategories", at = @At("HEAD"), cancellable = true)
      private static void neobridge$tabs(RecipeBookType type, CallbackInfoReturnable<List<RecipeBookCategories>> cir) {
         List<RecipeBookCategories> custom = RecipeBookManager.getCustomCategoriesOrEmpty(type);
         if (!custom.isEmpty()) {
            cir.setReturnValue(custom);
         }
      }
   }

   @Mixin(ClientRecipeBook.class)
   public abstract static class Book {
      @Inject(method = "getCategory", at = @At("HEAD"), cancellable = true)
      private static void neobridge$category(RecipeHolder<?> recipe, CallbackInfoReturnable<RecipeBookCategories> cir) {
         RecipeBookCategories custom = RecipeBookManager.neobridge$find(recipe);
         if (custom != null) {
            cir.setReturnValue(custom);
         }
      }

      @ModifyExpressionValue(
         method = "setupCollections",
         at = @At(value = "FIELD", target = "Lnet/minecraft/client/RecipeBookCategories;AGGREGATE_CATEGORIES:Ljava/util/Map;")
      )
      private Map<RecipeBookCategories, List<RecipeBookCategories>> neobridge$aggregates(Map<RecipeBookCategories, List<RecipeBookCategories>> vanilla) {
         return RecipeBookManager.getAggregateCategories();
      }
   }

   @Mixin(WorldCreationUiState.class)
   public abstract static class Customize {
      @Shadow
      public abstract WorldCreationUiState.WorldTypeEntry getWorldType();

      @ModifyReturnValue(method = "getPresetEditor", at = @At("RETURN"))
      private PresetEditor neobridge$editor(PresetEditor vanilla) {
         Holder<WorldPreset> preset = this.getWorldType().preset();
         return preset == null ? vanilla : preset.unwrapKey().map(PresetEditorManager::get).orElse(vanilla);
      }
   }
}
