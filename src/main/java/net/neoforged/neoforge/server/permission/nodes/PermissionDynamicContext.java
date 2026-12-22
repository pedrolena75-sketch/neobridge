package net.neoforged.neoforge.server.permission.nodes;

public final class PermissionDynamicContext<T> {
   private final PermissionDynamicContextKey<T> dynamic;
   private final T value;

   public PermissionDynamicContext(PermissionDynamicContextKey<T> dynamic, T value) {
      this.dynamic = dynamic;
      this.value = value;
   }

   public PermissionDynamicContextKey<T> getDynamic() {
      return this.dynamic;
   }

   public T getValue() {
      return this.value;
   }

   public String getSerializedValue() {
      return this.dynamic.serializer().apply(this.value);
   }
}
