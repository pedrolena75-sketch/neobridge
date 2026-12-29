/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.attachment;

public final class AttachmentInternals {
   private AttachmentInternals() {
   }
   private static <H extends net.neoforged.neoforge.attachment.AttachmentHolder> void copyAttachments(net.minecraft.core.HolderLookup.Provider p0, H p1, H p2, java.util.function.Predicate<net.neoforged.neoforge.attachment.AttachmentType<?>> p3) {
   }
   public static void copyChunkAttachmentsOnPromotion(net.minecraft.core.HolderLookup.Provider p0, net.neoforged.neoforge.attachment.AttachmentHolder.AsField p1, net.neoforged.neoforge.attachment.AttachmentHolder.AsField p2) {
   }
   public static void copyEntityAttachments(net.minecraft.world.entity.Entity p0, net.minecraft.world.entity.Entity p1, boolean p2) {
   }
   public static void onPlayerClone(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone p0) {
   }
   public static void onLivingConvert(net.neoforged.neoforge.event.entity.living.LivingConversionEvent.Post p0) {
   }
}
