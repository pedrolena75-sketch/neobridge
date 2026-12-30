package dev.neobridge.client;

import dev.neobridge.NeoBridge;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;

/**
 * Camadas de HUD do NeoForge (RegisterGuiLayersEvent). O HUD vanilla no Fabric nao e dividido em camadas, entao as
 * camadas dos mods sao desenhadas depois dele, na ordem relativa pedida entre si.
 */
public final class GuiLayerBridge {
   private static final List<GuiLayerBridge.Entry> LAYERS = new ArrayList<>();
   private static boolean installed;

   private GuiLayerBridge() {
   }

   public static synchronized void add(GuiLayerBridge.Position position, ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
      GuiLayerBridge.Entry entry = new GuiLayerBridge.Entry(id, layer);
      int index = other == null ? -1 : indexOf(other);
      switch (position) {
         case BELOW_ALL -> LAYERS.add(0, entry);
         case BELOW -> LAYERS.add(index >= 0 ? index : LAYERS.size(), entry);
         case ABOVE -> LAYERS.add(index >= 0 ? index + 1 : LAYERS.size(), entry);
         case ABOVE_ALL -> LAYERS.add(entry);
      }

      install();
   }

   public static synchronized void wrap(ResourceLocation id, UnaryOperator<LayeredDraw.Layer> wrapper) {
      int index = indexOf(id);
      if (index >= 0) {
         GuiLayerBridge.Entry old = LAYERS.get(index);
         LAYERS.set(index, new GuiLayerBridge.Entry(id, wrapper.apply(old.layer)));
      } else {
         NeoBridge.LOG.debug("wrapLayer({}) ignorado: camadas vanilla nao podem ser substituidas no Fabric", id);
      }
   }

   public static synchronized void remove(ResourceLocation id) {
      LAYERS.removeIf(e -> e.id.equals(id));
   }

   private static int indexOf(ResourceLocation id) {
      for (int i = 0; i < LAYERS.size(); i++) {
         if (LAYERS.get(i).id.equals(id)) {
            return i;
         }
      }

      return -1;
   }

   private static void install() {
      if (!installed) {
         installed = true;
         HudRenderCallback.EVENT.register((graphics, delta) -> {
            if (!Minecraft.getInstance().options.hideGui) {
               var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
               for (GuiLayerBridge.Entry e : List.copyOf(LAYERS)) {
                  if (bus.post(new net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre(graphics, delta, e.id, e.layer)).isCanceled()) {
                     continue;
                  }

                  try {
                     graphics.pose().pushPose();
                     e.layer.render(graphics, delta);
                     bus.post(new net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post(graphics, delta, e.id, e.layer));
                  } catch (RuntimeException ex) {
                     NeoBridge.LOG.error("Camada de HUD {} falhou", e.id, ex);
                  } finally {
                     graphics.pose().popPose();
                  }
               }
            }
         });
      }
   }

   public enum Position {
      BELOW_ALL,
      BELOW,
      ABOVE,
      ABOVE_ALL;
   }

   private record Entry(ResourceLocation id, LayeredDraw.Layer layer) {
   }
}
