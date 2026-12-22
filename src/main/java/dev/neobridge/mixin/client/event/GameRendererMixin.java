package dev.neobridge.mixin.client.event;

import com.mojang.datafixers.util.Pair;
import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   @Inject(method = "render", at = @At("HEAD"))
   private void neobridge$framePre(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderFrameEvent.Pre.class)) {
         bus.post(new RenderFrameEvent.Pre(deltaTracker));
      }
   }

   @Inject(method = "render", at = @At("TAIL"))
   private void neobridge$framePost(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderFrameEvent.Post.class)) {
         bus.post(new RenderFrameEvent.Post(deltaTracker));
      }
   }

   /** Shaders de mods NeoForge: carregados com o ResourceProvider da recarga, como no NeoForge. */
   @Inject(method = "reloadShaders", at = @At("TAIL"))
   private void neobridge$registerShaders(ResourceProvider provider, CallbackInfo ci) {
      List<Pair<ShaderInstance, Consumer<ShaderInstance>>> shaders = new ArrayList<>();
      ModLoader.postEvent(new RegisterShadersEvent(provider, shaders));
      for (Pair<ShaderInstance, Consumer<ShaderInstance>> pair : shaders) {
         pair.getSecond().accept(pair.getFirst());
      }
   }
}
