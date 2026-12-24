package net.neoforged.neoforge.common.util;

public class DataComponentUtil {
   public DataComponentUtil() {
   }
   public static <T extends net.minecraft.core.component.DataComponentHolder> net.minecraft.nbt.Tag wrapEncodingExceptions(T p0, com.mojang.serialization.Codec<T> p1, net.minecraft.core.HolderLookup.Provider p2, net.minecraft.nbt.Tag p3) {
      return (net.minecraft.nbt.Tag)dev.neobridge.runtime.LateLink.stub(net.minecraft.nbt.Tag.class, null, DataComponentUtil.class, "net/neoforged/neoforge/common/util/DataComponentUtil", "wrapEncodingExceptions");
   }
   public static <T extends net.minecraft.core.component.DataComponentHolder> net.minecraft.nbt.Tag wrapEncodingExceptions(T p0, com.mojang.serialization.Codec<T> p1, net.minecraft.core.HolderLookup.Provider p2) {
      return (net.minecraft.nbt.Tag)dev.neobridge.runtime.LateLink.stub(net.minecraft.nbt.Tag.class, null, DataComponentUtil.class, "net/neoforged/neoforge/common/util/DataComponentUtil", "wrapEncodingExceptions");
   }
   public static void logDataComponentSaveError(net.minecraft.core.component.DataComponentHolder p0, java.lang.Exception p1, net.minecraft.nbt.Tag p2) {
   }
}
