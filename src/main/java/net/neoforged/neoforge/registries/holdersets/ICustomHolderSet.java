package net.neoforged.neoforge.registries.holdersets;

public interface ICustomHolderSet<T> extends net.minecraft.core.HolderSet<T> {
   public abstract net.neoforged.neoforge.registries.holdersets.HolderSetType type();
   public default net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType serializationType() {
      return net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType.OBJECT;
   }
}
