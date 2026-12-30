/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.internal;

public class BrandingControl {
   private static java.util.List<java.lang.String> brandings;
   private static java.util.List<java.lang.String> brandingsNoMC;
   private static java.util.List<java.lang.String> overCopyrightBrandings;
   public BrandingControl() {
   }
   private static void computeBranding() {
   }
   private static java.util.List<java.lang.String> getBrandings(boolean p0, boolean p1) {
      return (java.util.List<java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, BrandingControl.class, "net/neoforged/neoforge/internal/BrandingControl", "getBrandings");
   }
   private static void computeOverCopyrightBrandings() {
   }
   public static void forEachLine(boolean p0, boolean p1, java.util.function.BiConsumer<java.lang.Integer, java.lang.String> p2) {
   }
   public static void forEachAboveCopyrightLine(java.util.function.BiConsumer<java.lang.Integer, java.lang.String> p0) {
   }
   public static java.lang.String getClientBranding() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, BrandingControl.class, "net/neoforged/neoforge/internal/BrandingControl", "getClientBranding");
   }
   public static java.lang.String getServerBranding() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, BrandingControl.class, "net/neoforged/neoforge/internal/BrandingControl", "getServerBranding");
   }
   public static net.minecraft.server.packs.resources.ResourceManagerReloadListener resourceManagerReloadListener() {
      return (net.minecraft.server.packs.resources.ResourceManagerReloadListener)dev.neobridge.runtime.LateLink.stub(net.minecraft.server.packs.resources.ResourceManagerReloadListener.class, null, BrandingControl.class, "net/neoforged/neoforge/internal/BrandingControl", "resourceManagerReloadListener");
   }
   private static void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager p0) {
   }

   /** Forge: o mesmo com os argumentos ao contrario. Aqui a marca do jogo e a do Fabric, por isso nao ha linhas. */
   public static void forEachLine(boolean includeMC, boolean reverse, java.util.function.ObjIntConsumer<String> lineConsumer) {
   }

   public static void forEachAboveCopyrightLine(java.util.function.ObjIntConsumer<String> lineConsumer) {
   }
}
