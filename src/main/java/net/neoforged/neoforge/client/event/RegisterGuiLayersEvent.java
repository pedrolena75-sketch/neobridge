/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.event;

import java.util.List;
import net.neoforged.neoforge.client.gui.GuiLayerManager;
import org.jetbrains.annotations.ApiStatus;
import dev.neobridge.client.GuiLayerBridge;
import java.util.function.UnaryOperator;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterGuiLayersEvent extends Event implements IModBusEvent {
   public void registerBelowAll(ResourceLocation id, LayeredDraw.Layer layer) {
      GuiLayerBridge.add(GuiLayerBridge.Position.BELOW_ALL, null, id, layer);
   }

   public void registerBelow(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
      GuiLayerBridge.add(GuiLayerBridge.Position.BELOW, other, id, layer);
   }

   public void registerAbove(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
      GuiLayerBridge.add(GuiLayerBridge.Position.ABOVE, other, id, layer);
   }

   public void registerAboveAll(ResourceLocation id, LayeredDraw.Layer layer) {
      GuiLayerBridge.add(GuiLayerBridge.Position.ABOVE_ALL, null, id, layer);
   }

   public void wrapLayer(ResourceLocation id, UnaryOperator<LayeredDraw.Layer> wrapper) {
      GuiLayerBridge.wrap(id, wrapper);
   }

   public void replaceLayer(ResourceLocation id, UnaryOperator<LayeredDraw.Layer> replacer) {
      GuiLayerBridge.wrap(id, replacer);
   }

    /**
     * Replace the layer with the given {@code id} with a new one.
     *
     * @param id          the id of the layer to replace
     * @param replacement the layer to replace it with
     * @throws IllegalArgumentException if a layer with the given {@code id} is not yet registered
     * @see #wrapLayer(ResourceLocation, UnaryOperator) use {@code wrapLayer} if you'd like to
     *      wrap the layer to apply pose stack transformations
     */
    public void replaceLayer(ResourceLocation id, LayeredDraw.Layer replacement) {
        wrapLayer(id, old -> replacement);
    }
}
