package dev.neobridge.config;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.neoforged.fml.config.ModConfig;

/** Vigia os ficheiros de config: mudar um com o jogo aberto chega ao mod sem reiniciar, como no NeoForge. */
public final class ConfigWatcher {
   private static final Map<Path, ModConfig> FILES = new ConcurrentHashMap<>();
   private static final Map<Path, WatchKey> FOLDERS = new ConcurrentHashMap<>();
   private static WatchService service;

   private ConfigWatcher() {
   }

   public static synchronized void watch(ModConfig config, Path file) {
      try {
         if (service == null) {
            service = FileSystems.getDefault().newWatchService();
            Thread thread = new Thread(ConfigWatcher::run, "NeoBridge config watcher");
            thread.setDaemon(true);
            thread.start();
         }

         FILES.values().remove(config); // a de servidor muda de pasta quando se muda de mundo
         FILES.put(file, config);
         Path folder = file.getParent();
         WatchKey key = FOLDERS.get(folder);
         if (key == null || !key.isValid()) {
            FOLDERS.put(folder, folder.register(service, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY));
         }
      } catch (IOException | UnsupportedOperationException e) {
         NeoBridge.LOG.debug("Sem vigia para {}: {}", file, e.toString());
      }
   }

   /** Larga a pasta de um mundo que fechou: no Windows uma pasta vigiada nao se deixa apagar. */
   public static synchronized void forget(ModConfig config) {
      FILES.values().remove(config);
      FOLDERS.entrySet().removeIf(entry -> {
         boolean unused = FILES.keySet().stream().noneMatch(file -> file.getParent().equals(entry.getKey()));
         if (unused) {
            entry.getValue().cancel();
         }

         return unused;
      });
   }

   private static void run() {
      try {
         while (true) {
            WatchKey key = service.take();
            Thread.sleep(200L); // um editor grava em varios passos
            for (WatchEvent<?> event : key.pollEvents()) {
               if (event.context() instanceof Path name) {
                  Path file = ((Path)key.watchable()).resolve(name);
                  ModConfig config = FILES.get(file);
                  if (config != null) {
                     config.neobridge$fileChanged(file);
                  }
               }
            }

            key.reset();
         }
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
      }
   }
}
