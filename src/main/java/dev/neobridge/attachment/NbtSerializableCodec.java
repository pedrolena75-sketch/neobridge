package dev.neobridge.attachment;

import org.jetbrains.annotations.Nullable;
import net.minecraft.nbt.EndTag;
import java.util.function.Supplier;
import java.util.function.Predicate;
import java.util.Objects;
import dev.neobridge.NeoBridge;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.DataResult;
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
      return codec(tag -> {
         S value = factory.apply(READING.get());
         value.deserializeNBT(registries(), (T)tag);
         return value;
      }, value -> value.serializeNBT(registries()));
   }

   @SuppressWarnings("unchecked")
   public static <S extends Tag, T> Codec<T> fromSerializer(net.neoforged.neoforge.attachment.IAttachmentSerializer<S, T> serializer) {
      return codec(tag -> serializer.read(READING.get(), (S)tag, registries()), value -> serializer.write(value, registries()));
   }

   /** Um valor que o mod nao quer gravar sai como END, que o AttachmentSaveMixin tira antes de ir para o disco. */
   private static <T> Codec<T> codec(Function<Tag, T> read, Function<T, Tag> write) {
      return Codec.PASSTHROUGH.flatXmap(
         dynamic -> attempt(() -> read.apply(dynamic.convert(NbtOps.INSTANCE).getValue())),
         value -> attempt(() -> new Dynamic<>(NbtOps.INSTANCE, Objects.requireNonNullElse(write.apply(value), EndTag.INSTANCE)))
      );
   }

   /** Como no NeoForge, um dado que rebenta perde-se sozinho e nao leva o chunk ou o jogador com ele. */
   private static <R> DataResult<R> attempt(Supplier<R> action) {
      try {
         return DataResult.success(action.get());
      } catch (RuntimeException e) {
         NeoBridge.LOG.error("Um attachment nao se conseguiu ler ou gravar", e);
         return DataResult.error(e::toString);
      }
   }

   public static <T> Codec<T> onlyIf(Codec<T> codec, Predicate<? super T> shouldSerialize) {
      return Codec.of(new Encoder<>() {
         @Override
         public <O> DataResult<O> encode(T value, DynamicOps<O> ops, O prefix) {
            return shouldSerialize.test(value) ? codec.encode(value, ops, prefix) : DataResult.success(ops.empty());
         }
      }, codec);
   }

   /** A copia por omissao do NeoForge: grava-se e le-se outra vez, ja com o dono novo. Null se nao for para copiar. */
   @Nullable
   public static <T> T copy(Codec<T> codec, T value, IAttachmentHolder holder) {
      var ops = registries().createSerializationContext(NbtOps.INSTANCE);
      Tag tag = codec.encodeStart(ops, value).result().orElse(EndTag.INSTANCE);
      if (tag == EndTag.INSTANCE) {
         return null;
      }

      IAttachmentHolder before = READING.get();
      reading(holder);
      try {
         return codec.parse(ops, tag).result().orElse(null);
      } finally {
         reading(before);
      }
   }

   static HolderLookup.Provider registries() {
      var server = ServerLifecycleHooks.getCurrentServer();
      return server != null ? server.registryAccess() : RegistryAccess.EMPTY;
   }
}
