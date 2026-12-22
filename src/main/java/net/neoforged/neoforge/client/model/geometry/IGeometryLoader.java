package net.neoforged.neoforge.client.model.geometry;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;

public interface IGeometryLoader<T extends IUnbakedGeometry<T>> {
   T read(JsonObject jsonObject, JsonDeserializationContext deserializationContext);
}
