package dev.neobridge.client;

import dev.neobridge.NeoBridge;
import dev.neobridge.compat.client.HudHeights;
import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Camadas de HUD do NeoForge. A vanilla desenha o HUD em metodos seguidos: cada um passa por {@link #vanilla}, que avisa
 * os mods (RenderGuiLayerEvent) e desenha as camadas deles no sitio pedido, entre as do jogo.
 */
public final class GuiLayerBridge {
   private static final List<GuiLayerBridge.Entry> LAYERS = new ArrayList<>();
   private static final Set<ResourceLocation> BARS = Set.of(
      VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL, VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.VEHICLE_HEALTH, VanillaGuiLayers.AIR_LEVEL
   );
   /** As camadas do jogo que ja passaram neste frame, e ate onde ja se desenhou a lista. */
   private static final Set<ResourceLocation> PASSED = new HashSet<>();
   private static int next;
   private static boolean custom;

   static {
      for (ResourceLocation id : List.of(
         VanillaGuiLayers.CAMERA_OVERLAYS, VanillaGuiLayers.CROSSHAIR, VanillaGuiLayers.HOTBAR, VanillaGuiLayers.JUMP_METER, VanillaGuiLayers.EXPERIENCE_BAR,
         VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL, VanillaGuiLayers.FOOD_LEVEL, VanillaGuiLayers.VEHICLE_HEALTH, VanillaGuiLayers.AIR_LEVEL,
         VanillaGuiLayers.SELECTED_ITEM_NAME, VanillaGuiLayers.SPECTATOR_TOOLTIP, VanillaGuiLayers.EXPERIENCE_LEVEL, VanillaGuiLayers.EFFECTS,
         VanillaGuiLayers.BOSS_OVERLAY, VanillaGuiLayers.SLEEP_OVERLAY, VanillaGuiLayers.DEMO_OVERLAY, VanillaGuiLayers.DEBUG_OVERLAY,
         VanillaGuiLayers.SCOREBOARD_SIDEBAR, VanillaGuiLayers.OVERLAY_MESSAGE, VanillaGuiLayers.TITLE, VanillaGuiLayers.CHAT, VanillaGuiLayers.TAB_LIST,
         VanillaGuiLayers.SUBTITLE_OVERLAY, VanillaGuiLayers.SAVING_INDICATOR
      )) {
         Vanilla layer = new Vanilla();
         LAYERS.add(new GuiLayerBridge.Entry(id, layer, layer));
      }
   }

   private GuiLayerBridge() {
   }

   public static synchronized void add(GuiLayerBridge.Position position, ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
      GuiLayerBridge.Entry entry = new GuiLayerBridge.Entry(id, layer, null);
      int index = other == null ? -1 : indexOf(other);
      switch (position) {
         case BELOW_ALL -> LAYERS.add(0, entry);
         case BELOW -> LAYERS.add(index >= 0 ? index : LAYERS.size(), entry);
         case ABOVE -> LAYERS.add(index >= 0 ? index + 1 : LAYERS.size(), entry);
         case ABOVE_ALL -> LAYERS.add(entry);
      }

      custom = true;
   }

   public static synchronized void wrap(ResourceLocation id, UnaryOperator<LayeredDraw.Layer> wrapper) {
      int index = indexOf(id);
      if (index < 0) {
         NeoBridge.LOG.warn("wrapLayer({}): nao ha camada de HUD com esse nome", id);
         return;
      }

      GuiLayerBridge.Entry old = LAYERS.get(index);
      LAYERS.set(index, new GuiLayerBridge.Entry(id, wrapper.apply(old.layer), old.vanilla));
      custom = true;
   }

   private static int indexOf(ResourceLocation id) {
      for (int i = 0; i < LAYERS.size(); i++) {
         if (LAYERS.get(i).id.equals(id)) {
            return i;
         }
      }

      return -1;
   }

   private static boolean active() {
      return custom || BridgeEventBus.heard(RenderGuiLayerEvent.Pre.class) || BridgeEventBus.heard(RenderGuiLayerEvent.Post.class);
   }

   public static void begin() {
      next = 0;
      PASSED.clear();
   }

   /** Uma camada do jogo; {@code draw} e o metodo da vanilla que a desenha. */
   public static void vanilla(ResourceLocation id, GuiGraphics graphics, Runnable draw) {
      HudHeights heights = (HudHeights)Minecraft.getInstance().gui;
      if (!active()) {
         draw.run();
         heights.neobridge$occupy(id);
         return;
      }

      int index = indexOf(id);
      if (!BARS.contains(id)) {
         // as barras a volta da hotbar vem noutra ordem na vanilla: o que os mods meteram entre elas fica para depois de todas
         upTo(index, graphics);
         next = Math.max(next, index + 1);
      }

      PASSED.add(id);
      GuiLayerBridge.Entry entry = LAYERS.get(index);
      entry.vanilla.draw = draw;
      try {
         if (render(entry, graphics)) {
            heights.neobridge$occupy(id);
         }
      } finally {
         entry.vanilla.draw = null;
      }
   }

   /** O que falta da lista, depois da ultima camada do jogo. */
   public static void finish(GuiGraphics graphics) {
      if (active()) {
         graphics.pose().pushPose();
         // a vanilla afasta cada camada da anterior e no fim volta ao zero: por baixo dos itens da hotbar
         graphics.pose().translate(0.0F, 0.0F, LayeredDraw.Z_SEPARATION * 25.0F);
         upTo(LAYERS.size(), graphics);
         graphics.pose().popPose();
      }
   }

   private static void upTo(int end, GuiGraphics graphics) {
      boolean drawn = false;
      for (; next < end; next++) {
         GuiLayerBridge.Entry entry = LAYERS.get(next);
         if (!Minecraft.getInstance().options.hideGui && !PASSED.contains(entry.id) && !entry.id.equals(VanillaGuiLayers.SAVING_INDICATOR)) {
            // as do jogo que este frame nao desenhou (sem montada, em criativo) tambem avisam, como no NeoForge
            render(entry, graphics);
            drawn = true;
         }
      }

      if (drawn) {
         graphics.flush();
      }
   }

   private static boolean render(GuiLayerBridge.Entry entry, GuiGraphics graphics) {
      DeltaTracker delta = Minecraft.getInstance().getDeltaTracker();
      if (NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Pre(graphics, delta, entry.id, entry.layer)).isCanceled()) {
         return false;
      }

      if (entry.vanilla != null) {
         entry.layer.render(graphics, delta);
      } else {
         graphics.pose().pushPose();
         try {
            entry.layer.render(graphics, delta);
         } catch (RuntimeException ex) {
            NeoBridge.LOG.error("Camada de HUD {} falhou", entry.id, ex);
         } finally {
            graphics.pose().popPose();
         }
      }

      NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Post(graphics, delta, entry.id, entry.layer));
      return true;
   }

   public enum Position {
      BELOW_ALL,
      BELOW,
      ABOVE,
      ABOVE_ALL;
   }

   private record Entry(ResourceLocation id, LayeredDraw.Layer layer, Vanilla vanilla) {
   }

   private static final class Vanilla implements LayeredDraw.Layer {
      private Runnable draw;

      @Override
      public void render(GuiGraphics graphics, DeltaTracker delta) {
         if (this.draw != null) {
            this.draw.run();
         }
      }
   }
}
