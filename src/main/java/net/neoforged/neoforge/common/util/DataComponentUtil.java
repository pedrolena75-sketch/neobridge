package net.neoforged.neoforge.common.util;

public class DataComponentUtil {
   public DataComponentUtil() {
   }
   public static <T extends net.minecraft.core.component.DataComponentHolder> net.minecraft.nbt.Tag wrapEncodingExceptions(T p0, com.mojang.serialization.Codec<T> p1, net.minecraft.core.HolderLookup.Provider p2, net.minecraft.nbt.Tag p3) {
      try {
         return p1.encode(p0, p2.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), p3).getOrThrow();
      } catch (Exception e) {
         logDataComponentSaveError(p0, e, p3);
         throw e;
      }
   }
   public static <T extends net.minecraft.core.component.DataComponentHolder> net.minecraft.nbt.Tag wrapEncodingExceptions(T p0, com.mojang.serialization.Codec<T> p1, net.minecraft.core.HolderLookup.Provider p2) {
      return wrapEncodingExceptions(p0, p1, p2, new net.minecraft.nbt.CompoundTag());
   }
   public static void logDataComponentSaveError(net.minecraft.core.component.DataComponentHolder p0, java.lang.Exception p1, net.minecraft.nbt.Tag p2) {
      dev.neobridge.NeoBridge.LOG.error("Falha ao gravar {} com os componentes {} em {}", p0, p0.getComponents(), p2, p1);
   }
}
