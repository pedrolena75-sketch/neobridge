package net.neoforged.neoforge.common.extensions;

public interface IHolderSetExtension<T> {
   public default void addInvalidationListener(java.lang.Runnable p0) {
   }
   public default net.neoforged.neoforge.common.extensions.IHolderSetExtension.SerializationType serializationType() {
      return null;
   }

   public enum SerializationType {
      UNKNOWN, STRING, LIST, OBJECT;
      private SerializationType() {
      }
   }
}
