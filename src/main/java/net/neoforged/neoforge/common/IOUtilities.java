package net.neoforged.neoforge.common;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

/** Escreve primeiro num ficheiro ao lado e so depois troca: se o jogo cair a meio, fica o ficheiro antigo inteiro. */
public final class IOUtilities {
   private static final String TEMP_FILE_SUFFIX = ".neoforge-tmp";

   private IOUtilities() {
   }

   /** Apaga os temporarios que ficaram na pasta de uma escrita interrompida; {@code prefix} null = todos. */
   public static void cleanupTempFiles(Path folder, String prefix) throws IOException {
      List<Path> leftovers;
      try (Stream<Path> files = Files.find(folder, 1, (path, attributes) -> attributes.isRegularFile() && isTemp(path, prefix))) {
         leftovers = files.toList();
      }
      for (Path file : leftovers) {
         Files.deleteIfExists(file);
      }
   }

   private static boolean isTemp(Path path, String prefix) {
      String name = path.getFileName().toString();
      return name.endsWith(TEMP_FILE_SUFFIX) && (prefix == null || name.startsWith(prefix));
   }

   public static void writeNbtCompressed(CompoundTag tag, Path path) throws IOException {
      atomicWrite(path, stream -> {
         // o writeCompressed fecha a stream; o flush para o disco ainda precisa dela aberta
         java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
         NbtIo.writeCompressed(tag, bytes);
         bytes.writeTo(stream);
      });
   }

   public static void writeNbt(CompoundTag tag, Path path) throws IOException {
      atomicWrite(path, stream -> {
         java.io.DataOutputStream data = new java.io.DataOutputStream(new java.io.BufferedOutputStream(stream));
         NbtIo.write(tag, data);
         data.flush();
      });
   }

   public static void atomicWrite(Path target, IOUtilities.WriteCallback callback) throws IOException {
      Path temp = Files.createTempFile(target.toAbsolutePath().getParent(), target.getFileName().toString(), TEMP_FILE_SUFFIX);
      try {
         try (FileChannel channel = FileChannel.open(temp, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            callback.write(new java.io.FilterOutputStream(Channels.newOutputStream(channel)) {
               @Override
               public void write(byte[] bytes, int offset, int length) throws IOException {
                  this.out.write(bytes, offset, length);
               }

               @Override
               public void close() throws IOException {
                  this.flush();
               }
            });
            channel.force(true);
         }
         try {
            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
         }
      } catch (IOException | RuntimeException e) {
         Files.deleteIfExists(temp);
         throw e;
      }
   }

   public interface WriteCallback {
      void write(OutputStream stream) throws IOException;
   }
}
