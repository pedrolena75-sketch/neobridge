package net.neoforged.neoforge.common.util;

public class DummySavedData extends net.minecraft.world.level.saveddata.SavedData {
   public static final net.neoforged.neoforge.common.util.DummySavedData DUMMY = null;
   private DummySavedData() {
   }
   public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag p0, net.minecraft.core.HolderLookup.Provider p1) {
      return null;
   }
   public void save(java.io.File p0, net.minecraft.core.HolderLookup.Provider p1) {
   }
}
