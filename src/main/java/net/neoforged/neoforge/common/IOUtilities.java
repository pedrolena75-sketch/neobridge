package net.neoforged.neoforge.common;

public final class IOUtilities {
   private static final java.lang.String TEMP_FILE_SUFFIX = null;
   private static final java.nio.file.OpenOption[] OPEN_OPTIONS = null;
   private IOUtilities() {
   }
   public static void cleanupTempFiles(java.nio.file.Path p0, java.lang.String p1) {
   }
   private static java.util.function.BiPredicate<java.nio.file.Path, java.nio.file.attribute.BasicFileAttributes> createPredicate(java.lang.String p0) {
      return (java.util.function.BiPredicate<java.nio.file.Path, java.nio.file.attribute.BasicFileAttributes>)dev.neobridge.runtime.LateLink.stub(java.util.function.BiPredicate.class, null, IOUtilities.class, "net/neoforged/neoforge/common/IOUtilities", "createPredicate");
   }
   public static void writeNbtCompressed(net.minecraft.nbt.CompoundTag p0, java.nio.file.Path p1) {
   }
   public static void writeNbt(net.minecraft.nbt.CompoundTag p0, java.nio.file.Path p1) {
   }
   public static void atomicWrite(java.nio.file.Path p0, net.neoforged.neoforge.common.IOUtilities.WriteCallback p1) {
   }

   public interface WriteCallback {
      public abstract void write(java.io.OutputStream p0);
   }
}
