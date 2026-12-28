package dev.neobridge.config;

import dev.neobridge.NeoBridge;
import dev.neobridge.loader.Toml;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * O ficheiro de cada config de mod: grava-o quando o mod chama save() e volta a le-lo quando alguem o edita com o jogo
 * aberto. Nos dois casos avisa o mod (ModConfigEvent.Reloading).
 */
public final class ConfigWatcher {
   private static final Map<ModConfigSpec, ConfigWatcher.Entry> FILES = new ConcurrentHashMap<>();
   private static boolean started;

   private ConfigWatcher() {
   }

   private static final class Entry {
      final Path file;
      final Runnable changed;
      volatile FileTime seen;

      Entry(Path file, Runnable changed) {
         this.file = file;
         this.changed = changed;
         this.seen = modified(file);
      }
   }

   public static synchronized void watch(ModConfigSpec spec, Path file, Runnable changed) {
      FILES.put(spec, new ConfigWatcher.Entry(file, changed));
      if (!started) {
         started = true;
         Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "NeoBridge configs");
            t.setDaemon(true);
            return t;
         }).scheduleWithFixedDelay(ConfigWatcher::poll, 2, 2, TimeUnit.SECONDS);
      }
   }

   public static void forget(ModConfigSpec spec) {
      FILES.remove(spec);
   }

   /** Grava os valores atuais no ficheiro e avisa o mod. Sem ficheiro (config ainda por registar) nao ha onde gravar. */
   public static void save(ModConfigSpec spec) {
      ConfigWatcher.Entry entry = FILES.get(spec);
      if (entry == null) {
         return;
      }

      try {
         synchronized (entry) {
            Files.createDirectories(entry.file.getParent());
            Files.writeString(entry.file, ConfigIO.write(spec), StandardCharsets.UTF_8);
            entry.seen = modified(entry.file);
         }
      } catch (IOException e) {
         NeoBridge.LOG.error("Falha ao gravar o config {}", entry.file, e);
      }

      entry.changed.run();
   }

   private static void poll() {
      FILES.forEach((spec, entry) -> {
         try {
            synchronized (entry) {
               FileTime now = modified(entry.file);
               if (now == null || now.equals(entry.seen)) {
                  return;
               }

               entry.seen = now;
               ConfigIO.load(spec, Toml.parse(Files.readString(entry.file, StandardCharsets.UTF_8)));
            }

            NeoBridge.LOG.info("Config {} mudou no disco: relido", entry.file.getFileName());
            entry.changed.run();
         } catch (Exception e) {
            // a meio de ser editado: fica com os valores que tinha e volta a ler na proxima gravacao
            NeoBridge.LOG.warn("O config {} mudou mas nao se consegue ler: {}", entry.file, e.toString());
         }
      });
   }

   private static FileTime modified(Path file) {
      try {
         return Files.getLastModifiedTime(file);
      } catch (IOException e) {
         return null;
      }
   }
}
