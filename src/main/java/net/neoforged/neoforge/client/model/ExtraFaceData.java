package net.neoforged.neoforge.client.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Cor, luz e sombra que um modelo pode dar a uma face ("neoforge_data"). A cor no JSON e ARGB: numero ou texto hexadecimal. */
public record ExtraFaceData(int color, int blockLight, int skyLight, boolean ambientOcclusion) {
   public static final ExtraFaceData DEFAULT = new ExtraFaceData(0xFFFFFFFF, 0, 0, true);
   public static final Codec<Integer> COLOR = Codec.either(Codec.INT, Codec.STRING)
      .xmap(either -> either.map(i -> i, text -> (int)Long.parseLong(text, 16)), color -> Either.right(Integer.toHexString(color)));
   public static final Codec<ExtraFaceData> CODEC = RecordCodecBuilder.create(
      i -> i.group(
            COLOR.optionalFieldOf("color", 0xFFFFFFFF).forGetter(ExtraFaceData::color),
            Codec.intRange(0, 15).optionalFieldOf("block_light", 0).forGetter(ExtraFaceData::blockLight),
            Codec.intRange(0, 15).optionalFieldOf("sky_light", 0).forGetter(ExtraFaceData::skyLight),
            Codec.BOOL.optionalFieldOf("ambient_occlusion", true).forGetter(ExtraFaceData::ambientOcclusion)
         )
         .apply(i, ExtraFaceData::new)
   );

   public static ExtraFaceData read(JsonElement json, ExtraFaceData fallback) {
      return json == null ? fallback : CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
   }
}
