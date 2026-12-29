/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.gui.map;

public final class MapDecorationRendererManager {
   private static final java.util.Map<net.minecraft.world.level.saveddata.maps.MapDecorationType, net.neoforged.neoforge.client.gui.map.IMapDecorationRenderer> RENDERERS = null;
   private static boolean initialized;
   private MapDecorationRendererManager() {
   }
   public static boolean render(net.minecraft.world.level.saveddata.maps.MapDecoration p0, com.mojang.blaze3d.vertex.PoseStack p1, net.minecraft.client.renderer.MultiBufferSource p2, net.minecraft.world.level.saveddata.maps.MapItemSavedData p3, net.minecraft.client.resources.MapDecorationTextureManager p4, boolean p5, int p6, int p7) {
      return false;
   }
   public static void init() {
   }
}
