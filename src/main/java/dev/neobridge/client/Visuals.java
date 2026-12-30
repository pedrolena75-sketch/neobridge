package dev.neobridge.client;

import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.NeoModManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.atlas.SpriteSources;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.RegisterEntitySpectatorShadersEvent;
import net.neoforged.neoforge.client.event.RegisterNamedRenderTypesEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.common.NeoForge;
import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.Nullable;

/** O que os mixins de VisualMixins precisam de guardar ou perguntar. */
public final class Visuals {
   public static final Map<EntityType<?>, ResourceLocation> SPECTATOR_SHADERS = new HashMap<>();
   /** A textura do veu do fluido que se esta a desenhar em vez da da agua, ou null. So no fio do jogo. */
   @Nullable
   private static ResourceLocation overlay;

   private Visuals() {
   }

   public static BridgeEventBus bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   static void register() {
      NeoModManager.postToAll(c -> new RegisterSpriteSourceTypesEvent(SpriteSources.TYPES), "registrar fontes de sprites");
      NeoModManager.postToAll(
         c -> new RegisterNamedRenderTypesEvent(net.neoforged.neoforge.client.NamedRenderTypeManager.NEOBRIDGE$NAMED), "registrar camadas com nome"
      );
      net.neoforged.neoforge.client.NamedRenderTypeManager.neobridge$ready();
      NeoModManager.postToAll(c -> new RegisterEntitySpectatorShadersEvent(SPECTATOR_SHADERS), "registrar shaders de espectador");
   }

   /** O veu da agua, com outra textura. */
   public static void drawOverlay(Minecraft mc, PoseStack poseStack, ResourceLocation texture) {
      overlay = texture;
      try {
         ScreenEffectRenderer.renderWater(mc, poseStack);
      } finally {
         overlay = null;
      }
   }

   public static ResourceLocation overlayOr(ResourceLocation water) {
      return overlay == null ? water : overlay;
   }

   /** true se um mod nao quer que se desenhe o fogo, a agua ou o bloco a frente dos olhos. */
   public static boolean screenEffectDenied(PoseStack poseStack, RenderBlockScreenEffectEvent.OverlayType type, BlockState state, BlockPos pos) {
      return bus().hasListeners(RenderBlockScreenEffectEvent.class)
         && bus().post(new RenderBlockScreenEffectEvent(Minecraft.getInstance().player, poseStack, type, state, pos)).isCanceled();
   }

   /** Os efeitos que os mods querem mostrar no inventario. */
   public static Collection<MobEffectInstance> inInventory(Collection<MobEffectInstance> effects) {
      if (!IClientMobEffectExtensions.neobridge$any()) {
         return effects;
      }

      List<MobEffectInstance> shown = new ArrayList<>(effects);
      shown.removeIf(effect -> !IClientMobEffectExtensions.of(effect).isVisibleInInventory(effect));
      return shown;
   }
}
