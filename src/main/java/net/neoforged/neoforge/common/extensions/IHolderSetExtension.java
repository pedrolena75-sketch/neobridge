package net.neoforged.neoforge.common.extensions;

public interface IHolderSetExtension<T> {
   public default void addInvalidationListener(java.lang.Runnable p0) {
   }
   public default net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType serializationType() {
      return (net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType.class, this, IHolderSetExtension.class, "net/neoforged/neoforge/common/extensions/IHolderSetExtension", "serializationType");
   }

   public enum SerializationType {
      UNKNOWN, STRING, LIST, OBJECT;
      private SerializationType() {
      }
   }
}
