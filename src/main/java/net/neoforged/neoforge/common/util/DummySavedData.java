package net.neoforged.neoforge.common.util;

public class DummySavedData extends net.minecraft.world.level.saveddata.SavedData {
   public static final net.neoforged.neoforge.common.util.DummySavedData DUMMY = new net.neoforged.neoforge.common.util.DummySavedData();
   private DummySavedData() {
   }
   public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag p0, net.minecraft.core.HolderLookup.Provider p1) {
      return (net.minecraft.nbt.CompoundTag)dev.neobridge.runtime.LateLink.stub(net.minecraft.nbt.CompoundTag.class, this, DummySavedData.class, "net/neoforged/neoforge/common/util/DummySavedData", "save");
   }
   public void save(java.io.File p0, net.minecraft.core.HolderLookup.Provider p1) {
   }
}
