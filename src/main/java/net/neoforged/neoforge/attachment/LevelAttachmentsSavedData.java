/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.attachment;

public class LevelAttachmentsSavedData extends net.minecraft.world.level.saveddata.SavedData {
   private static final java.lang.String NAME = null;
   private net.minecraft.server.level.ServerLevel level;
   public LevelAttachmentsSavedData(net.minecraft.server.level.ServerLevel p0) {
      this.level = p0;
   }
   public LevelAttachmentsSavedData(net.minecraft.server.level.ServerLevel p0, net.minecraft.nbt.CompoundTag p1) {
      this.level = p0;
   }
   public static void init(net.minecraft.server.level.ServerLevel p0) {
   }
   public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag p0, net.minecraft.core.HolderLookup.Provider p1) {
      return (net.minecraft.nbt.CompoundTag)dev.neobridge.runtime.LateLink.stub(net.minecraft.nbt.CompoundTag.class, this, LevelAttachmentsSavedData.class, "net/neoforged/neoforge/attachment/LevelAttachmentsSavedData", "save");
   }
   public boolean isDirty() {
      return false;
   }
}
