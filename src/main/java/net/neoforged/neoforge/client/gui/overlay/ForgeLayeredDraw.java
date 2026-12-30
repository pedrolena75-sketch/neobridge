/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.gui.overlay;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.FieldsAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@FieldsAreNonnullByDefault
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public final class ForgeLayeredDraw extends LayeredDraw {
   private static int unknown = 0;
   private final Map<ResourceLocation, Layer> namedLayers = new HashMap<>();
   private final Map<ResourceLocation, Entry<LayeredDraw, BooleanSupplier>> subLayerStacks = new HashMap<>();
   private final List<ResourceLocation> order = new LinkedList<>();
   private final List<ResourceLocation> expectedNames = new ArrayList<>();
   private final ResourceLocation name;
   public static final ResourceLocation PRE_SLEEP_STACK = ResourceLocation.withDefaultNamespace("pre_sleep_phase");
   public static final ResourceLocation CAMERA_OVERLAY = ResourceLocation.withDefaultNamespace("camera_overlay");
   public static final ResourceLocation CROSSHAIR = ResourceLocation.withDefaultNamespace("crosshair");
   public static final ResourceLocation HOTBAR = ResourceLocation.withDefaultNamespace("hotbar");
   public static final ResourceLocation EXPERIENCE = ResourceLocation.withDefaultNamespace("experience");
   public static final ResourceLocation POTION_EFFECTS = ResourceLocation.withDefaultNamespace("potion_effects");
   public static final ResourceLocation BOSS_OVERLAY = ResourceLocation.withDefaultNamespace("boss_overlay");
   public static final ResourceLocation POST_SLEEP_STACK = ResourceLocation.withDefaultNamespace("post_sleep_phase");
   public static final ResourceLocation DEMO_OVERLAY = ResourceLocation.withDefaultNamespace("demo");
   public static final ResourceLocation DEBUG_OVERLAY = ResourceLocation.withDefaultNamespace("debug");
   public static final ResourceLocation SCOREBOARD = ResourceLocation.withDefaultNamespace("scoreboard");
   public static final ResourceLocation HOTBAR_MESSAGE = ResourceLocation.withDefaultNamespace("hotbar_message");
   public static final ResourceLocation TITLE_OVERLAY = ResourceLocation.withDefaultNamespace("title");
   public static final ResourceLocation CHAT_OVERLAY = ResourceLocation.withDefaultNamespace("chat_overlay");
   public static final ResourceLocation TAB_LIST = ResourceLocation.withDefaultNamespace("tab_list");
   public static final ResourceLocation SUBTITLE_OVERLAY = ResourceLocation.withDefaultNamespace("subtitle");
   public static final ResourceLocation VANILLA_ROOT = ResourceLocation.withDefaultNamespace("vanilla_root");
   public static final ResourceLocation SLEEP_OVERLAY = ResourceLocation.withDefaultNamespace("sleep_overlay");
   public static final ImmutableList<ResourceLocation> PRE_LIST = ImmutableList.of(CAMERA_OVERLAY, CROSSHAIR, HOTBAR, EXPERIENCE, POTION_EFFECTS, BOSS_OVERLAY);
   public static final ImmutableList<ResourceLocation> POST_LIST = ImmutableList.of(
      DEMO_OVERLAY, DEBUG_OVERLAY, SCOREBOARD, HOTBAR_MESSAGE, TITLE_OVERLAY, CHAT_OVERLAY, TAB_LIST, SUBTITLE_OVERLAY
   );
   public static final ImmutableList<ResourceLocation> COMBINE_LIST = ImmutableList.of(PRE_SLEEP_STACK, SLEEP_OVERLAY, POST_SLEEP_STACK);

   @Internal
   public ForgeLayeredDraw(ResourceLocation name, List<ResourceLocation> layers) {
      this.name = name;
      this.expectedNames.addAll(layers);
   }

   public ForgeLayeredDraw(ResourceLocation name) {
      this.name = name;
   }

   @Deprecated
   public ForgeLayeredDraw add(LayeredDraw layeredDraw, BooleanSupplier booleanSupplier) {
      return this.add(this.getNextPreName(), layeredDraw, booleanSupplier);
   }

   public ForgeLayeredDraw add(ResourceLocation name, LayeredDraw layeredDraw, BooleanSupplier supplier) {
      if (this.isNameAvailable(name)) {
         this.subLayerStacks.put(name, Map.entry(layeredDraw, supplier));
         this.order.add(name);
      } else {
         this.nameTakenWarning(name);
      }

      return this;
   }

   @Deprecated
   @Override
   public LayeredDraw add(Layer layer) {
      this.add(this.getNextPreName(), layer);
      return this;
   }

   public ForgeLayeredDraw add(ResourceLocation targetStack, ResourceLocation name, Layer layer) {
      this.locateStack(targetStack).ifPresentOrElse(stack -> stack.add(name, layer), () -> this.stackNotPresentWarning(targetStack));
      return this;
   }

   public ForgeLayeredDraw add(ResourceLocation name, Layer layer) {
      if (this.isNameAvailable(name)) {
         this.namedLayers.put(name, layer);
         this.order.add(name);
      } else {
         this.nameTakenWarning(name);
      }

      return this;
   }

   public ForgeLayeredDraw putAbove(ResourceLocation expectedStack, ResourceLocation target, ResourceLocation destination) {
      this.locateStack(expectedStack)
         .ifPresentOrElse(stack -> stack.move(target, destination, ForgeLayeredDraw.LayerOffset.ABOVE), () -> this.stackNotPresentWarning(expectedStack));
      return this;
   }

   public ForgeLayeredDraw putBelow(ResourceLocation expectedStack, ResourceLocation target, ResourceLocation destination) {
      this.locateStack(expectedStack)
         .ifPresentOrElse(stack -> stack.move(target, destination, ForgeLayeredDraw.LayerOffset.BELOW), () -> this.stackNotPresentWarning(expectedStack));
      return this;
   }

   public ForgeLayeredDraw move(ResourceLocation target, ResourceLocation destination, ForgeLayeredDraw.LayerOffset offset) {
      if (!this.order.contains(target)) {
         this.layerNotPresentWarning(target);
         return this;
      } else {
         int loc = this.order.indexOf(destination);
         if (loc == -1) {
            this.layerNotPresentWarning(destination);
            return this;
         } else {
            this.order.remove(target);
            this.order.add(loc + (offset == ForgeLayeredDraw.LayerOffset.ABOVE ? 1 : 0), target);
            return this;
         }
      }
   }

   public ForgeLayeredDraw addAbove(ResourceLocation expectedStack, ResourceLocation newLayer, ResourceLocation otherLayer, Layer layer) {
      this.locateStack(expectedStack).ifPresentOrElse(stack -> {
         if (!stack.isNameAvailable(otherLayer)) {
            stack.add(newLayer, layer).move(newLayer, otherLayer, ForgeLayeredDraw.LayerOffset.ABOVE);
         } else {
            this.layerNotPresentWarning(otherLayer);
         }
      }, () -> this.stackNotPresentWarning(expectedStack));
      return this;
   }

   public ForgeLayeredDraw addAbove(ResourceLocation newLayer, ResourceLocation otherLayer, Layer layer) {
      return this.addAbove(this.name, newLayer, otherLayer, layer);
   }

   public ForgeLayeredDraw addBelow(ResourceLocation expectedStack, ResourceLocation newLayer, ResourceLocation otherLayer, Layer layer) {
      this.locateStack(expectedStack).ifPresentOrElse(stack -> {
         if (!stack.isNameAvailable(otherLayer)) {
            stack.add(newLayer, layer).move(newLayer, otherLayer, ForgeLayeredDraw.LayerOffset.BELOW);
         } else {
            this.layerNotPresentWarning(otherLayer);
         }
      }, () -> this.stackNotPresentWarning(expectedStack));
      return this;
   }

   public ForgeLayeredDraw addBelow(ResourceLocation newLayer, ResourceLocation otherLayer, Layer layer) {
      return this.addBelow(this.name, newLayer, otherLayer, layer);
   }

   public ForgeLayeredDraw addWithCondition(ResourceLocation targetStack, ResourceLocation name, Layer layer, BooleanSupplier condition) {
      this.locateStack(targetStack).ifPresentOrElse(stack -> stack.addWithCondition(name, layer, condition), () -> this.stackNotPresentWarning(targetStack));
      return this;
   }

   public ForgeLayeredDraw addWithCondition(ResourceLocation name, Layer layer, BooleanSupplier condition) {
      this.add(name, layer).addConditionTo(name, condition);
      return this;
   }

   public ForgeLayeredDraw addConditionTo(ResourceLocation targetStack, ResourceLocation targetLayer, BooleanSupplier condition) {
      this.locateStack(targetStack).ifPresentOrElse(stack -> stack.addConditionTo(targetLayer, condition), () -> this.stackNotPresentWarning(targetStack));
      return this;
   }

   public ForgeLayeredDraw addConditionTo(ResourceLocation targetLayer, BooleanSupplier condition) {
      Layer result = this.namedLayers.computeIfPresent(targetLayer, (name, layer) -> (guiGraphics, deltaTracker) -> {
            if (condition.getAsBoolean()) {
               layer.render(guiGraphics, deltaTracker);
            }
         });
      if (result == null) {
         this.layerNotPresentWarning(targetLayer);
      }

      return this;
   }

   @Internal
   public ForgeLayeredDraw resolveLayers() {
      if (!this.order.isEmpty()) {
         
      }

      if (this.namedLayers.size() + this.subLayerStacks.size() < this.order.size()) {
         LogUtils.getLogger()
            .warn(
               "Found {} unbound pre-defined layer names when resolving gui overlay order. This is not an error, but potentially indicates a mod directly modifying Gui instead of using this api.",
               this.order.size() - this.namedLayers.size()
            );
      }

      this.resolveNested();
      this.order.clear();
      return this;
   }

   /** As camadas pela ordem em que se desenham, com as condicoes ja postas em cada uma. */
   public void neobridge$forEach(java.util.function.BiConsumer<ResourceLocation, Layer> action) {
      for (ResourceLocation id : this.order) {
         Entry<LayeredDraw, BooleanSupplier> stack = this.subLayerStacks.get(id);
         if (stack == null) {
            action.accept(id, this.namedLayers.get(id));
         } else if (stack.getKey() instanceof ForgeLayeredDraw nested) {
            nested.neobridge$forEach((name, layer) -> action.accept(name, name.getNamespace().equals("minecraft") ? layer : (graphics, delta) -> {
               if (stack.getValue().getAsBoolean()) {
                  layer.render(graphics, delta);
               }
            }));
         } else {
            action.accept(id, (graphics, delta) -> {
               if (stack.getValue().getAsBoolean()) {
                  stack.getKey().render(graphics, delta);
               }
            });
         }
      }
   }

   private void resolveNested() {
      for (ResourceLocation layerName : this.order) {
         if (this.subLayerStacks.containsKey(layerName)) {
            Entry<LayeredDraw, BooleanSupplier> entry = this.subLayerStacks.get(layerName);
            if (entry.getKey() instanceof ForgeLayeredDraw resolveable) {
               resolveable.resolveNested();
            }

            super.add((gg, tr) -> {
               if (entry.getValue().getAsBoolean()) {
                  entry.getKey().render(gg, tr);
               }
            });
         } else {
            super.add(this.namedLayers.get(layerName));
         }
      }
   }

   public Optional<ForgeLayeredDraw> locateStack(ResourceLocation targetStack) {
      if (!this.name.equals(targetStack)) {
         for (Entry<LayeredDraw, BooleanSupplier> value : this.subLayerStacks.values()) {
            if (value.getKey() instanceof ForgeLayeredDraw searchable) {
               Optional<ForgeLayeredDraw> res = searchable.locateStack(targetStack);
               if (res.isPresent()) {
                  return res;
               }
            }
         }

         return Optional.empty();
      } else {
         return Optional.of(this);
      }
   }

   @Nullable
   public LayeredDraw getChild(ResourceLocation childName) {
      return this.locateStack(childName).orElse(null);
   }

   @Nullable
   public Layer getLayer(ResourceLocation layerName) {
      return this.namedLayers.get(layerName);
   }

   private ResourceLocation getNextPreName() {
      return this.expectedNames.isEmpty() ? ResourceLocation.fromNamespaceAndPath("unknown", "layer_" + unknown++) : this.expectedNames.removeFirst();
   }

   public ResourceLocation getName() {
      return this.name;
   }

   private void stackNotPresentWarning(ResourceLocation stackName) {
      LogUtils.getLogger().warn("Target stack {} was not present anywhere. Is your ResourceLocation correct?", stackName);
   }

   private void layerNotPresentWarning(ResourceLocation layer) {
      LogUtils.getLogger().warn("Expected layer {} was not found in stack {}, no layer modifications have been made.", layer, this.name);
   }

   private void nameTakenWarning(ResourceLocation layer) {
      LogUtils.getLogger().warn("Name {} was already present in {} and cannot be re-used.", layer, this.name);
   }

   private boolean isNameAvailable(ResourceLocation name) {
      return !this.namedLayers.containsKey(name) && !this.subLayerStacks.containsKey(name);
   }

   public static enum LayerOffset {
      ABOVE,
      BELOW;
   }
}
