package net.neoforged.neoforge.common.extensions;

public interface ILevelReaderExtension {
   public default boolean isAreaLoaded(net.minecraft.core.BlockPos p0, int p1) {
      return ((net.minecraft.world.level.LevelReader)this).hasChunksAt(p0.offset(-p1, -p1, -p1), p0.offset(p1, p1, p1));
   }
   public default <T> net.minecraft.core.Holder<T> holderOrThrow(net.minecraft.resources.ResourceKey<T> p0) {
      return (net.minecraft.core.Holder<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Holder.class, this, ILevelReaderExtension.class, "net/neoforged/neoforge/common/extensions/ILevelReaderExtension", "holderOrThrow");
   }
   public default <T> java.util.Optional<net.minecraft.core.Holder.Reference<T>> holder(net.minecraft.resources.ResourceKey<T> p0) {
      return (java.util.Optional<net.minecraft.core.Holder.Reference<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, ILevelReaderExtension.class, "net/neoforged/neoforge/common/extensions/ILevelReaderExtension", "holder");
   }
}
