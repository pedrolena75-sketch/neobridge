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
   /** O dono cujos attachments estao a ser lidos, posto pelo AttachmentReadMixin. */
   private static final ThreadLocal<IAttachmentHolder> READING = new ThreadLocal<>();

   private NbtSerializableCodec() {
   }

   /**
    * O AttachmentReadMixin abre e fecha aqui a leitura de cada dono. O codec do Fabric nao recebe o dono, mas o NeoForge
    * passa-o ao construtor e ao serializer do mod: sem isto chegava la null, um mod que o use rebentava a ler e a
    * gravacao seguinte escrevia por cima com o valor por omissao.
    */
   public static void reading(IAttachmentHolder holder) {
      if (holder == null) {
         READING.remove();
      } else {
         READING.set(holder);
      }
   }

   @SuppressWarnings("unchecked")
   public static <S extends INBTSerializable<T>, T extends Tag> Codec<S> create(Function<IAttachmentHolder, S> factory) {
      return Codec.PASSTHROUGH.xmap(dynamic -> {
         S value = factory.apply(READING.get());
         value.deserializeNBT(registries(), (T)dynamic.convert(NbtOps.INSTANCE).getValue());
         return value;
      }, value -> new Dynamic<>(NbtOps.INSTANCE, value.serializeNBT(registries())));
   }

   @SuppressWarnings("unchecked")
   public static <S extends Tag, T> Codec<T> fromSerializer(net.neoforged.neoforge.attachment.IAttachmentSerializer<S, T> serializer) {
      return Codec.PASSTHROUGH.xmap(
         dynamic -> serializer.read(READING.get(), (S)dynamic.convert(NbtOps.INSTANCE).getValue(), registries()),
         value -> new Dynamic<>(NbtOps.INSTANCE, serializer.write(value, registries()))
      );
   }

   private static HolderLookup.Provider registries() {
      var server = ServerLifecycleHooks.getCurrentServer();
      return server != null ? server.registryAccess() : RegistryAccess.EMPTY;
   }
}
