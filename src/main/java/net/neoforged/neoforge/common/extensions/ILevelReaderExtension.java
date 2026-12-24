package net.neoforged.neoforge.common.extensions;

public interface ILevelReaderExtension {
   public default boolean isAreaLoaded(net.minecraft.core.BlockPos p0, int p1) {
      return false;
   }
   public default <T> net.minecraft.core.Holder<T> holderOrThrow(net.minecraft.resources.ResourceKey<T> p0) {
      return null;
   }
   public default <T> java.util.Optional<net.minecraft.core.Holder.Reference<T>> holder(net.minecraft.resources.ResourceKey<T> p0) {
      return null;
   }
}
