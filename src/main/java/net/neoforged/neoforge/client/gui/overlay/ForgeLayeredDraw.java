package net.neoforged.neoforge.client.gui.overlay;

import dev.neobridge.client.GuiLayerBridge;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;

/**
 * As camadas do HUD como o Forge 1.21.1 as arruma: pilhas com nome, umas dentro das outras. A pilha que o evento entrega
 * escreve no GuiLayerBridge, onde ja estao as camadas dos mods NeoForge; as que um mod criar guardam as suas. As camadas
 * do proprio jogo nao se mexem: o HUD vanilla e desenhado antes, inteiro.
 */
public final class ForgeLayeredDraw extends LayeredDraw {
   public static final ResourceLocation PRE_SLEEP_STACK = ResourceLocation.withDefaultNamespace("pre_sleep_stack");
   public static final ResourceLocation CAMERA_OVERLAY = ResourceLocation.withDefaultNamespace("camera_overlay");
   public static final ResourceLocation CROSSHAIR = ResourceLocation.withDefaultNamespace("crosshair");
   public static final ResourceLocation HOTBAR = ResourceLocation.withDefaultNamespace("hotbar");
   public static final ResourceLocation EXPERIENCE = ResourceLocation.withDefaultNamespace("experience");
   public static final ResourceLocation POTION_EFFECTS = ResourceLocation.withDefaultNamespace("potion_effects");
   public static final ResourceLocation BOSS_OVERLAY = ResourceLocation.withDefaultNamespace("boss_overlay");
   public static final ResourceLocation POST_SLEEP_STACK = ResourceLocation.withDefaultNamespace("post_sleep_stack");
   public static final ResourceLocation DEMO_OVERLAY = ResourceLocation.withDefaultNamespace("demo_overlay");
   public static final ResourceLocation DEBUG_OVERLAY = ResourceLocation.withDefaultNamespace("debug_overlay");
   public static final ResourceLocation SCOREBOARD = ResourceLocation.withDefaultNamespace("scoreboard");
   public static final ResourceLocation HOTBAR_MESSAGE = ResourceLocation.withDefaultNamespace("hotbar_message");
   public static final ResourceLocation TITLE_OVERLAY = ResourceLocation.withDefaultNamespace("title_overlay");
   public static final ResourceLocation CHAT_OVERLAY = ResourceLocation.withDefaultNamespace("chat_overlay");
   public static final ResourceLocation TAB_LIST = ResourceLocation.withDefaultNamespace("tab_list");
   public static final ResourceLocation SUBTITLE_OVERLAY = ResourceLocation.withDefaultNamespace("subtitle_overlay");
   public static final ResourceLocation VANILLA_ROOT = ResourceLocation.withDefaultNamespace("vanilla_root");
   public static final ResourceLocation SLEEP_OVERLAY = ResourceLocation.withDefaultNamespace("sleep_overlay");

   private final ResourceLocation name;
   private final boolean root;
   private final List<Named> layers = new ArrayList<>();

   public ForgeLayeredDraw(ResourceLocation name) {
      this(name, false);
   }

   private ForgeLayeredDraw(ResourceLocation name, boolean root) {
      this.name = name;
      this.root = root;
   }

   public static ForgeLayeredDraw neobridge$root() {
      return new ForgeLayeredDraw(VANILLA_ROOT, true);
   }

   private ForgeLayeredDraw put(ResourceLocation id, ResourceLocation other, boolean above, LayeredDraw.Layer layer) {
      if (this.root) {
         GuiLayerBridge.add(
            other == null ? GuiLayerBridge.Position.ABOVE_ALL : above ? GuiLayerBridge.Position.ABOVE : GuiLayerBridge.Position.BELOW, other, id, layer
         );
      }

      int index = other == null ? -1 : this.indexOf(other);
      this.layers.add(index < 0 ? this.layers.size() : above ? index + 1 : index, new Named(id, layer));
      return this;
   }

   private int indexOf(ResourceLocation id) {
      for (int i = 0; i < this.layers.size(); i++) {
         if (id.equals(this.layers.get(i).id())) {
            return i;
         }
      }

      return -1;
   }

   private static LayeredDraw.Layer when(BooleanSupplier condition, LayeredDraw.Layer layer) {
      return (graphics, delta) -> {
         if (condition.getAsBoolean()) {
            layer.render(graphics, delta);
         }
      };
   }

   /** So corre numa pilha criada por um mod: a principal e desenhada pelo GuiLayerBridge. */
   @Override
   public void render(GuiGraphics graphics, DeltaTracker delta) {
      graphics.pose().pushPose();
      for (Named layer : this.layers) {
         layer.layer().render(graphics, delta);
         graphics.pose().translate(0.0F, 0.0F, LayeredDraw.Z_SEPARATION);
      }

      graphics.pose().popPose();
   }

   @Override
   public LayeredDraw add(LayeredDraw.Layer layer) {
      return this.put(ResourceLocation.fromNamespaceAndPath("neobridge", "unnamed_" + this.layers.size()), null, true, layer);
   }

   @Override
   public ForgeLayeredDraw add(LayeredDraw child, BooleanSupplier condition) {
      return this.add(ResourceLocation.fromNamespaceAndPath("neobridge", "unnamed_" + this.layers.size()), child, condition);
   }

   public ForgeLayeredDraw add(ResourceLocation name, LayeredDraw child, BooleanSupplier condition) {
      return this.put(name, null, true, when(condition, child::render));
   }

   public ForgeLayeredDraw add(ResourceLocation name, LayeredDraw.Layer layer) {
      return this.put(name, null, true, layer);
   }

   public ForgeLayeredDraw add(ResourceLocation targetStack, ResourceLocation name, LayeredDraw.Layer layer) {
      return this.put(name, null, true, layer);
   }

   public ForgeLayeredDraw addAbove(ResourceLocation newLayer, ResourceLocation otherLayer, LayeredDraw.Layer layer) {
      return this.put(newLayer, otherLayer, true, layer);
   }

   public ForgeLayeredDraw addAbove(ResourceLocation expectedStack, ResourceLocation newLayer, ResourceLocation otherLayer, LayeredDraw.Layer layer) {
      return this.put(newLayer, otherLayer, true, layer);
   }

   public ForgeLayeredDraw addBelow(ResourceLocation newLayer, ResourceLocation otherLayer, LayeredDraw.Layer layer) {
      return this.put(newLayer, otherLayer, false, layer);
   }

   public ForgeLayeredDraw addBelow(ResourceLocation expectedStack, ResourceLocation newLayer, ResourceLocation otherLayer, LayeredDraw.Layer layer) {
      return this.put(newLayer, otherLayer, false, layer);
   }

   public ForgeLayeredDraw addWithCondition(ResourceLocation name, LayeredDraw.Layer layer, BooleanSupplier condition) {
      return this.put(name, null, true, when(condition, layer));
   }

   public ForgeLayeredDraw addWithCondition(ResourceLocation targetStack, ResourceLocation name, LayeredDraw.Layer layer, BooleanSupplier condition) {
      return this.put(name, null, true, when(condition, layer));
   }

   public ForgeLayeredDraw addConditionTo(ResourceLocation targetLayer, BooleanSupplier condition) {
      if (this.root) {
         GuiLayerBridge.wrap(targetLayer, layer -> when(condition, layer));
      }

      this.layers.replaceAll(l -> l.id().equals(targetLayer) ? new Named(l.id(), when(condition, l.layer())) : l);
      return this;
   }

   public ForgeLayeredDraw addConditionTo(ResourceLocation targetStack, ResourceLocation targetLayer, BooleanSupplier condition) {
      return this.addConditionTo(targetLayer, condition);
   }

   public ForgeLayeredDraw putAbove(ResourceLocation expectedStack, ResourceLocation target, ResourceLocation destination) {
      return this.moveTo(target, destination, true);
   }

   public ForgeLayeredDraw putBelow(ResourceLocation expectedStack, ResourceLocation target, ResourceLocation destination) {
      return this.moveTo(target, destination, false);
   }

   private ForgeLayeredDraw moveTo(ResourceLocation target, ResourceLocation destination, boolean above) {
      int index = this.indexOf(target);
      if (index >= 0 && this.indexOf(destination) >= 0 && !target.equals(destination)) {
         Named moved = this.layers.remove(index);
         if (this.root) {
            GuiLayerBridge.remove(target);
         }

         this.put(moved.id(), destination, above, moved.layer());
      }

      return this;
   }

   public ForgeLayeredDraw resolveLayers() {
      return this;
   }

   /** As pilhas do jogo respondem todas pela principal, que e onde as camadas acabam. */
   public Optional<ForgeLayeredDraw> locateStack(ResourceLocation targetStack) {
      boolean here = targetStack.equals(this.name) || this.root && (targetStack.equals(PRE_SLEEP_STACK) || targetStack.equals(POST_SLEEP_STACK));
      return here ? Optional.of(this) : Optional.empty();
   }

   public LayeredDraw.Layer getLayer(ResourceLocation layerName) {
      int index = this.indexOf(layerName);
      return index < 0 ? null : this.layers.get(index).layer();
   }

   public ResourceLocation getName() {
      return this.name;
   }

   private record Named(ResourceLocation id, LayeredDraw.Layer layer) {
   }
}
