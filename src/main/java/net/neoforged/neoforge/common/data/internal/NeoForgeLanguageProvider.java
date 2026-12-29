/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeLanguageProvider extends net.neoforged.neoforge.common.data.LanguageProvider {
   public NeoForgeLanguageProvider(net.minecraft.data.PackOutput p0) {
      super((net.minecraft.data.PackOutput)null, (java.lang.String)null, (java.lang.String)null);
   }
   protected void addTranslations() {
   }
   private <T> void addColored(net.minecraft.tags.TagKey<T> p0, java.lang.String p1) {
   }
   public java.lang.String getName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NeoForgeLanguageProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeLanguageProvider", "getName");
   }
}
