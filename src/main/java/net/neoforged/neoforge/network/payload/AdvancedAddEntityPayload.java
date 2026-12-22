package net.neoforged.neoforge.network.payload;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

/** Dados extra de spawn (IEntityWithComplexSpawn.writeSpawnData), enviados no mesmo bundle que o pacote de spawn. */
public record AdvancedAddEntityPayload(int entityId, byte[] customSpawnData) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<AdvancedAddEntityPayload> TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath("neoforge", "advanced_add_entity")
   );
   public static final StreamCodec<FriendlyByteBuf, AdvancedAddEntityPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, AdvancedAddEntityPayload::entityId, ByteBufCodecs.byteArray(Integer.MAX_VALUE), AdvancedAddEntityPayload::customSpawnData,
      AdvancedAddEntityPayload::new
   );

   public AdvancedAddEntityPayload(Entity entity) {
      this(entity.getId(), writeCustomSpawnData(entity));
   }

   private static byte[] writeCustomSpawnData(Entity entity) {
      if (!(entity instanceof IEntityWithComplexSpawn complex)) {
         return new byte[0];
      }

      RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), entity.registryAccess());
      try {
         complex.writeSpawnData(buf);
         byte[] data = new byte[buf.readableBytes()];
         buf.readBytes(data);
         return data;
      } finally {
         buf.release();
      }
   }

   @Override
   public CustomPacketPayload.Type<AdvancedAddEntityPayload> type() {
      return TYPE;
   }
}
