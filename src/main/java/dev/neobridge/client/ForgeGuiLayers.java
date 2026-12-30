package dev.neobridge.client;

import dev.neobridge.NeoModManager;
import java.util.Map;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.AddGuiOverlayLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.gui.overlay.ForgeLayeredDraw;

/**
 * As camadas de ecra dos mods Forge (AddGuiOverlayLayersEvent). O Forge da-lhes uma arvore com as camadas do jogo; aqui a
 * arvore leva marcadores no lugar delas, e o que os mods lhe puserem passa para o GuiLayerBridge na mesma ordem.
 * shortcut: mudar uma camada do proprio jogo de sitio nao tem efeito, quando um mod o fizer.
 */
final class ForgeGuiLayers {
   private static final Map<ResourceLocation, ResourceLocation> VANILLA = Map.ofEntries(
      Map.entry(ForgeLayeredDraw.CAMERA_OVERLAY, VanillaGuiLayers.CAMERA_OVERLAYS),
      Map.entry(ForgeLayeredDraw.CROSSHAIR, VanillaGuiLayers.CROSSHAIR),
      Map.entry(ForgeLayeredDraw.HOTBAR, VanillaGuiLayers.HOTBAR),
      Map.entry(ForgeLayeredDraw.EXPERIENCE, VanillaGuiLayers.EXPERIENCE_LEVEL),
      Map.entry(ForgeLayeredDraw.POTION_EFFECTS, VanillaGuiLayers.EFFECTS),
      Map.entry(ForgeLayeredDraw.BOSS_OVERLAY, VanillaGuiLayers.BOSS_OVERLAY),
      Map.entry(ForgeLayeredDraw.SLEEP_OVERLAY, VanillaGuiLayers.SLEEP_OVERLAY),
      Map.entry(ForgeLayeredDraw.DEMO_OVERLAY, VanillaGuiLayers.DEMO_OVERLAY),
      Map.entry(ForgeLayeredDraw.DEBUG_OVERLAY, VanillaGuiLayers.DEBUG_OVERLAY),
      Map.entry(ForgeLayeredDraw.SCOREBOARD, VanillaGuiLayers.SCOREBOARD_SIDEBAR),
      Map.entry(ForgeLayeredDraw.HOTBAR_MESSAGE, VanillaGuiLayers.OVERLAY_MESSAGE),
      Map.entry(ForgeLayeredDraw.TITLE_OVERLAY, VanillaGuiLayers.TITLE),
      Map.entry(ForgeLayeredDraw.CHAT_OVERLAY, VanillaGuiLayers.CHAT),
      Map.entry(ForgeLayeredDraw.TAB_LIST, VanillaGuiLayers.TAB_LIST),
      Map.entry(ForgeLayeredDraw.SUBTITLE_OVERLAY, VanillaGuiLayers.SUBTITLE_OVERLAY)
   );
   private static ResourceLocation last;

   private ForgeGuiLayers() {
   }

   private static final class Marker implements LayeredDraw.Layer {
      private LayeredDraw.Layer target;

      @Override
      public void render(GuiGraphics graphics, DeltaTracker delta) {
         this.target.render(graphics, delta);
      }
   }

   static void register() {
      java.util.Map<ResourceLocation, Marker> markers = new java.util.HashMap<>();
      ForgeLayeredDraw root = new ForgeLayeredDraw(ForgeLayeredDraw.VANILLA_ROOT);
      root.add(ForgeLayeredDraw.PRE_SLEEP_STACK, stack(ForgeLayeredDraw.PRE_SLEEP_STACK, ForgeLayeredDraw.PRE_LIST, markers), () -> true);
      root.add(ForgeLayeredDraw.SLEEP_OVERLAY, marker(ForgeLayeredDraw.SLEEP_OVERLAY, markers));
      root.add(ForgeLayeredDraw.POST_SLEEP_STACK, stack(ForgeLayeredDraw.POST_SLEEP_STACK, ForgeLayeredDraw.POST_LIST, markers), () -> true);
      AddGuiOverlayLayersEvent event = new AddGuiOverlayLayersEvent(root);
      NeoModManager.postToAll(c -> event, "registrar camadas de HUD (Forge)");
      last = null;
      root.neobridge$forEach((id, layer) -> {
         ResourceLocation vanilla = VANILLA.get(id);
         Marker marker = markers.get(id);
         if (vanilla == null || marker == null) {
            GuiLayerBridge.add(last == null ? GuiLayerBridge.Position.BELOW_ALL : GuiLayerBridge.Position.ABOVE, last, id, layer);
            last = id;
            return;
         }

         if (layer != marker) {
            GuiLayerBridge.wrap(vanilla, old -> {
               marker.target = old;
               return layer;
            });
         }

         // a barra de itens do Forge e uma camada so: por cima dela e por cima da vida, da fome e do resto
         last = id.equals(ForgeLayeredDraw.HOTBAR) ? VanillaGuiLayers.SPECTATOR_TOOLTIP : vanilla;
      });
   }

   private static ForgeLayeredDraw stack(ResourceLocation name, Iterable<ResourceLocation> ids, Map<ResourceLocation, Marker> markers) {
      ForgeLayeredDraw stack = new ForgeLayeredDraw(name);
      ids.forEach(id -> stack.add(id, marker(id, markers)));
      return stack;
   }

   private static Marker marker(ResourceLocation id, Map<ResourceLocation, Marker> markers) {
      return markers.computeIfAbsent(id, i -> new Marker());
   }
}
