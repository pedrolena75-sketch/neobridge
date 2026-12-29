/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Contas com transformacoes, e a leitura das transformacoes nos JSON de modelos. */
public final class TransformationHelper {
   public TransformationHelper() {
   }

   public static Quaternionf quatFromXYZ(Vector3f xyz, boolean degrees) {
      return quatFromXYZ(xyz.x, xyz.y, xyz.z, degrees);
   }

   public static Quaternionf quatFromXYZ(float[] xyz, boolean degrees) {
      return quatFromXYZ(xyz[0], xyz[1], xyz[2], degrees);
   }

   public static Quaternionf quatFromXYZ(float x, float y, float z, boolean degrees) {
      float unit = degrees ? Mth.DEG_TO_RAD : 1.0F;
      return new Quaternionf().rotationXYZ(x * unit, y * unit, z * unit);
   }

   public static Quaternionf makeQuaternion(float[] values) {
      return new Quaternionf(values[0], values[1], values[2], values[3]);
   }

   public static Vector3f lerp(Vector3f from, Vector3f to, float progress) {
      return new Vector3f(from).lerp(to, progress);
   }

   public static Quaternionf slerp(Quaternionfc from, Quaternionfc to, float progress) {
      return from.slerp(to, progress, new Quaternionf());
   }

   public static Transformation slerp(Transformation one, Transformation that, float progress) {
      return new Transformation(
         lerp(one.getTranslation(), that.getTranslation(), progress),
         slerp(one.getLeftRotation(), that.getLeftRotation(), progress),
         lerp(one.getScale(), that.getScale(), progress),
         slerp(one.getRightRotation(), that.getRightRotation(), progress)
      );
   }

   public static boolean epsilonEquals(Vector4f a, Vector4f b, float epsilon) {
      return a.equals(b, epsilon);
   }

   private static Transformation aroundOrigin(Transformation transform, Vector3f origin) {
      return origin.equals(0.0F, 0.0F, 0.0F)
         ? transform
         : new Transformation(new Matrix4f().translation(origin).mul(transform.getMatrix()).translate(-origin.x, -origin.y, -origin.z));
   }

   public static class Deserializer implements JsonDeserializer<Transformation> {
      private static final Set<String> KEYS = Set.of("translation", "rotation", "left_rotation", "scale", "post-rotation", "right_rotation", "origin");

      @Override
      public Transformation deserialize(JsonElement json, Type type, JsonDeserializationContext context) throws JsonParseException {
         if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
            if (json.getAsString().equals("identity")) {
               return Transformation.identity();
            }
            throw new JsonParseException("TRSR: nome desconhecido: " + json.getAsString());
         }
         if (json.isJsonArray()) {
            return new Transformation(parseMatrix(json));
         }
         if (!json.isJsonObject()) {
            throw new JsonParseException("TRSR: esperava uma lista ou um objeto, veio: " + json);
         }

         JsonObject object = json.getAsJsonObject();
         if (object.has("matrix") && object.size() == 1) {
            return new Transformation(parseMatrix(object.get("matrix")));
         }
         if (!KEYS.containsAll(object.keySet())) {
            throw new JsonParseException("TRSR: so aceita 'matrix' sozinha, ou " + KEYS + "; veio: " + object.keySet());
         }

         JsonElement left = either(object, "rotation", "left_rotation");
         JsonElement right = either(object, "post-rotation", "right_rotation");
         JsonElement scale = object.get("scale");
         Transformation transform = new Transformation(
            object.has("translation") ? new Vector3f(parseFloatArray(object.get("translation"), 3, "Translation")) : null,
            left == null ? null : parseRotation(left),
            scale == null
               ? null
               : scale.isJsonPrimitive() ? new Vector3f(scale.getAsFloat()) : new Vector3f(parseFloatArray(scale, 3, "Scale")),
            right == null ? null : parseRotation(right)
         );
         return aroundOrigin(transform, object.has("origin") ? parseOrigin(object) : TransformationHelper.TransformOrigin.OPPOSING_CORNER.getVector());
      }

      private static JsonElement either(JsonObject object, String key, String alias) {
         if (object.has(key) && object.has(alias)) {
            throw new JsonParseException("TRSR: '" + key + "' e '" + alias + "' sao a mesma coisa, so pode vir uma");
         }
         return object.has(key) ? object.get(key) : object.get(alias);
      }

      private static Vector3f parseOrigin(JsonObject object) {
         JsonElement json = object.get("origin");
         if (json.isJsonArray()) {
            return new Vector3f(parseFloatArray(json, 3, "Origin"));
         }
         TransformationHelper.TransformOrigin origin = json.isJsonPrimitive() ? TransformationHelper.TransformOrigin.fromString(json.getAsString()) : null;
         if (origin == null) {
            throw new JsonParseException("Origin: esperava uma lista, 'center', 'corner' ou 'opposing-corner', veio: " + json);
         }
         return origin.getVector();
      }

      /** Tres linhas de quatro; a quarta linha e sempre 0, 0, 0, 1. */
      public static Matrix4f parseMatrix(JsonElement json) {
         if (!json.isJsonArray() || json.getAsJsonArray().size() != 3) {
            throw new JsonParseException("Matrix: esperava uma lista de 3 linhas, veio: " + json);
         }
         Matrix4f matrix = new Matrix4f();
         for (int row = 0; row < 3; row++) {
            float[] values = parseFloatArray(json.getAsJsonArray().get(row), 4, "Matrix row");
            for (int column = 0; column < 4; column++) {
               matrix.set(column, row, values[column]);
            }
         }
         return matrix;
      }

      public static float[] parseFloatArray(JsonElement json, int length, String prefix) {
         if (!json.isJsonArray()) {
            throw new JsonParseException(prefix + ": esperava uma lista, veio: " + json);
         }
         JsonArray array = json.getAsJsonArray();
         if (array.size() != length) {
            throw new JsonParseException(prefix + ": esperava " + length + " numeros, vieram " + array.size());
         }
         float[] values = new float[length];
         for (int i = 0; i < length; i++) {
            try {
               values[i] = array.get(i).getAsFloat();
            } catch (RuntimeException e) {
               throw new JsonParseException(prefix + ": nao e um numero: " + array.get(i), e);
            }
         }
         return values;
      }

      /** Um eixo e os graus: {"x": 90}. */
      public static Quaternionf parseAxisRotation(JsonElement json) {
         if (!json.isJsonObject() || json.getAsJsonObject().size() != 1) {
            throw new JsonParseException("Rotacao de eixo: esperava um objeto com um so eixo, veio: " + json);
         }
         Map.Entry<String, JsonElement> entry = json.getAsJsonObject().entrySet().iterator().next();
         Axis axis = switch (entry.getKey()) {
            case "x" -> Axis.XP;
            case "y" -> Axis.YP;
            case "z" -> Axis.ZP;
            default -> throw new JsonParseException("Rotacao de eixo: esperava x, y ou z, veio: " + entry.getKey());
         };
         try {
            return axis.rotationDegrees(entry.getValue().getAsFloat());
         } catch (RuntimeException e) {
            throw new JsonParseException("Rotacao de eixo: nao e um numero: " + entry.getValue(), e);
         }
      }

      /** Um eixo, uma lista de eixos, [x, y, z] em graus, ou um quaterniao [x, y, z, w]. */
      public static Quaternionf parseRotation(JsonElement json) {
         if (json.isJsonObject()) {
            return parseAxisRotation(json);
         }
         if (!json.isJsonArray()) {
            throw new JsonParseException("Rotation: esperava uma lista ou um objeto, veio: " + json);
         }
         JsonArray array = json.getAsJsonArray();
         if (!array.isEmpty() && array.get(0).isJsonObject()) {
            Quaternionf rotation = new Quaternionf();
            for (JsonElement axis : array) {
               rotation.mul(parseAxisRotation(axis));
            }
            return rotation;
         }
         return array.size() == 3 ? quatFromXYZ(parseFloatArray(json, 3, "Rotation"), true) : makeQuaternion(parseFloatArray(json, 4, "Rotation"));
      }
   }

   public enum TransformOrigin implements StringRepresentable {
      CENTER(new Vector3f(0.5F, 0.5F, 0.5F), "center"),
      CORNER(new Vector3f(), "corner"),
      OPPOSING_CORNER(new Vector3f(1.0F, 1.0F, 1.0F), "opposing-corner");

      private final Vector3f vec;
      private final String name;

      TransformOrigin(Vector3f vec, String name) {
         this.vec = vec;
         this.name = name;
      }

      public Vector3f getVector() {
         return this.vec;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public static TransformationHelper.TransformOrigin fromString(String name) {
         for (TransformationHelper.TransformOrigin origin : values()) {
            if (origin.name.equals(name)) {
               return origin;
            }
         }
         return null;
      }
   }
}
