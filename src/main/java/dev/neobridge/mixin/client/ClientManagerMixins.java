package dev.neobridge.mixin.client;

import org.spongepowered.asm.mixin.injection.Constant;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintCache;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.neoforged.neoforge.client.ColorResolverManager;
import net.neoforged.neoforge.client.DimensionTransitionScreenManager;
import net.neoforged.neoforge.client.EntitySpectatorShaderManager;
import net.neoforged.neoforge.client.PresetEditorManager;
import net.neoforged.neoforge.client.RecipeBookManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Os sitios do jogo que perguntam aos gestores do cliente do NeoForge pelo que os mods registaram. */
public final class ClientManagerMixins {
   private ClientManagerMixins() {
   }
   @Mixin(ClientLevel.class)
   public abstract static class TintCaches {
      @Shadow
      @Final
      private Object2ObjectArrayMap<ColorResolver, BlockTintCache> tintCaches;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$colorResolvers(CallbackInfo ci) {
         ColorResolverManager.registerBlockTintCaches((ClientLevel)(Object)this, this.tintCaches);
      }
   }

   @Mixin(GameRenderer.class)
   public abstract static class Spectator {
      @Shadow
      private ResourceLocation postEffectId;

      @Shadow
      protected abstract void setPostEffect(ResourceLocation id);

      @Inject(method = "checkEntityPostEffect", at = @At("TAIL"))
      private void neobridge$modShader(Entity entity, CallbackInfo ci) {
         ResourceLocation shader = this.postEffectId != null || entity == null ? null : EntitySpectatorShaderManager.get(entity.getType());
         if (shader != null) {
            this.setPostEffect(shader);
         }
      }
   }

   @Mixin(WorldCreationUiState.class)
   public abstract static class Presets {
      @Shadow
      public abstract WorldCreationUiState.WorldTypeEntry getWorldType();

      @ModifyReturnValue(method = "getPresetEditor", at = @At("RETURN"))
      private PresetEditor neobridge$modEditor(PresetEditor editor) {
         Holder<WorldPreset> preset = this.getWorldType().preset();
         PresetEditor own = preset == null ? null : preset.unwrapKey().map(PresetEditorManager::get).orElse(null);
         return own != null ? own : editor;
      }
   }

   @Mixin(ClientRecipeBook.class)
   public abstract static class SearchCategories {
      @Shadow
      private Map<ExtendedRecipeBookCategory, List<RecipeCollection>> collectionsByTab;

      @Inject(method = "rebuildCollections", at = @At("TAIL"))
      private void neobridge$modCategories(CallbackInfo ci) {
         if (RecipeBookManager.getSearchCategories().isEmpty()) {
            return;
         }

         Map<ExtendedRecipeBookCategory, List<RecipeCollection>> tabs = new HashMap<>(this.collectionsByTab);
         RecipeBookManager.getSearchCategories()
            .forEach((tab, included) -> tabs.put(tab, included.stream().flatMap(category -> tabs.getOrDefault(category, List.of()).stream()).toList()));
         this.collectionsByTab = Map.copyOf(tabs);
      }
   }

   /** As abas de procura dos mods estao sempre a vista, como a do jogo. */
   @Mixin(net.minecraft.client.gui.screens.recipebook.RecipeBookComponent.class)
   public abstract static class SearchTabs {
      @WrapOperation(method = "updateTabs", constant = @Constant(classValue = net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory.class))
      private boolean neobridge$modSearch(Object category, Operation<Boolean> original) {
         return original.call(category) || RecipeBookManager.getSearchCategories().containsKey(category);
      }
   }

   /** O ecra de "a carregar o terreno" que um mod queira para entrar ou sair de uma dimensao sua. */
   @Mixin(ClientPacketListener.class)
   public abstract static class Transition {
      @Unique
      private net.minecraft.resources.ResourceKey<Level> neobridge$from;

      @Inject(method = "handleRespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V", shift = At.Shift.AFTER))
      private void neobridge$leaving(CallbackInfo ci) {
         Level level = Minecraft.getInstance().level;
         this.neobridge$from = level == null ? null : level.dimension();
      }

      @WrapOperation(method = "startWaitingForNewLevel", at = @At(value = "NEW", target = "(Ljava/util/function/BooleanSupplier;Lnet/minecraft/client/gui/screens/ReceivingLevelScreen$Reason;)Lnet/minecraft/client/gui/screens/ReceivingLevelScreen;"))
      private ReceivingLevelScreen neobridge$modScreen(
         BooleanSupplier ready, ReceivingLevelScreen.Reason reason, Operation<ReceivingLevelScreen> original, @Local(argsOnly = true) ClientLevel level
      ) {
         net.minecraft.resources.ResourceKey<Level> from = this.neobridge$from;
         this.neobridge$from = null;
         return from == null ? original.call(ready, reason) : DimensionTransitionScreenManager.getScreen(level.dimension(), from).create(ready, reason);
      }
   }
}
