package net.neoforged.neoforge.client.model.data;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

public final class ModelData {
   public static final ModelData EMPTY = builder().build();
   private final Map<ModelProperty<?>, Object> properties;

   private ModelData(Map<ModelProperty<?>, Object> properties) {
      this.properties = properties;
   }

   public static ModelData.Builder builder() {
      return new ModelData.Builder(null);
   }

   public static <T> ModelData of(ModelProperty<T> property, T value) {
      return builder().with(property, value).build();
   }

   public Set<ModelProperty<?>> getProperties() {
      return Collections.unmodifiableSet(this.properties.keySet());
   }

   public boolean has(ModelProperty<?> property) {
      return this.properties.containsKey(property);
   }

   @SuppressWarnings("unchecked")
   public <T> T get(ModelProperty<T> property) {
      return (T)this.properties.get(property);
   }

   public ModelData.Builder derive() {
      return new ModelData.Builder(this);
   }

   public static final class Builder {
      private final Map<ModelProperty<?>, Object> properties = new IdentityHashMap<>();

      private Builder(ModelData parent) {
         if (parent != null) {
            this.properties.putAll(parent.properties);
         }
      }

      public <T> ModelData.Builder with(ModelProperty<T> property, T value) {
         if (!property.test(value)) {
            throw new IllegalArgumentException("Valor invalido para a propriedade " + property);
         }

         this.properties.put(property, value);
         return this;
      }

      public ModelData build() {
         return new ModelData(Map.copyOf(this.properties));
      }
   }
}
