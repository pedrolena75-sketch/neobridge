package dev.neobridge.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Codec para AttachmentType.serializable(): o Fabric so aceita Codec, o NeoForge usa INBTSerializable. */
public final class NbtSerializableCodec {
   private NbtSerializableCodec() {
   }

   @SuppressWarnings("unchecked")
   public static <S extends INBTSerializable<T>, T extends Tag> Codec<S> create(Function<IAttachmentHolder, S> factory) {
      return Codec.PASSTHROUGH.xmap(dynamic -> {
         S value = factory.apply(null);
         value.deserializeNBT(registries(), (T)dynamic.convert(NbtOps.INSTANCE).getValue());
         return value;
      }, value -> new Dynamic<>(NbtOps.INSTANCE, value.serializeNBT(registries())));
   }

   @SuppressWarnings("unchecked")
   public static <S extends Tag, T> Codec<T> fromSerializer(net.neoforged.neoforge.attachment.IAttachmentSerializer<S, T> serializer) {
      return Codec.PASSTHROUGH.xmap(
         dynamic -> serializer.read(null, (S)dynamic.convert(NbtOps.INSTANCE).getValue(), registries()),
         value -> new Dynamic<>(NbtOps.INSTANCE, serializer.write(value, registries()))
      );
   }

   private static HolderLookup.Provider registries() {
      var server = ServerLifecycleHooks.getCurrentServer();
      return server != null ? server.registryAccess() : RegistryAccess.EMPTY;
   }
}
