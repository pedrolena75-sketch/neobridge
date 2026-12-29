package dev.neobridge.loader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class JarInJar {
   static final String METADATA = "META-INF/jarjar/metadata.json";

   private JarInJar() {
   }

   static List<Path> extract(Path jar, Path outDir) throws IOException {
      List<Path> out = new ArrayList<>();

      try (ZipFile zip = new ZipFile(jar.toFile())) {
         ZipEntry meta = zip.getEntry("META-INF/jarjar/metadata.json");
         if (meta == null) {
            return out;
         }

         InputStreamReader reader = new InputStreamReader(zip.getInputStream(meta), StandardCharsets.UTF_8);

         JsonObject root;
         try {
            root = JsonParser.parseReader(reader).getAsJsonObject();
         } catch (Throwable var17) {
            try {
               reader.close();
            } catch (Throwable var16) {
               var17.addSuppressed(var16);
            }

            throw var17;
         }

         reader.close();
         if (!root.has("jars")) {
            return out;
         }

         Files.createDirectories(outDir);

         for (JsonElement el : root.getAsJsonArray("jars")) {
            if (el.getAsJsonObject().has("path")) {
               String path = el.getAsJsonObject().get("path").getAsString();
               ZipEntry entry = zip.getEntry(path);
               if (entry != null) {
                  Path target = outDir.resolve(Path.of(path).getFileName().toString());
                  if (!Files.exists(target) || Files.size(target) != entry.getSize()) {
                     try (InputStream in = zip.getInputStream(entry)) {
                        Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                     }
                  }

                  out.add(target);
               }
            }
         }
      }

      return out;
   }

   static JarInJar.Kind kind(Path jar) throws IOException {
      JarInJar.Kind var2;
      try (ZipFile zip = new ZipFile(jar.toFile())) {
         if (zip.getEntry("META-INF/neoforge.mods.toml") != null || ForgeJars.isForge(zip)) {
            return JarInJar.Kind.NEOFORGE_MOD;
         }

         if (zip.getEntry("fabric.mod.json") != null) {
            return JarInJar.Kind.FABRIC_MOD;
         }

         var2 = JarInJar.Kind.LIBRARY;
      }

      return var2;
   }

   /** Um jar sem mods.toml que se diz biblioteca do FML: o NeoForge carrega-o, e ao que traz dentro. */
   static boolean isFmlLibrary(Path jar) throws IOException {
      try (java.util.jar.JarFile file = new java.util.jar.JarFile(jar.toFile())) {
         java.util.jar.Manifest manifest = file.getManifest();
         String type = manifest == null ? null : manifest.getMainAttributes().getValue("FMLModType");
         return ("LIBRARY".equals(type) || "GAMELIBRARY".equals(type)) && kind(jar) == JarInJar.Kind.LIBRARY;
      }
   }

   static String firstClass(Path jar) throws IOException {
      try (ZipFile zip = new ZipFile(jar.toFile())) {
         Enumeration<? extends ZipEntry> entries = zip.entries();

         while (entries.hasMoreElements()) {
            String name = entries.nextElement().getName();
            if (name.endsWith(".class") && !name.startsWith("META-INF/") && !name.equals("module-info.class")) {
               return name;
            }
         }
      }

      return null;
   }

   static enum Kind {
      NEOFORGE_MOD,
      FABRIC_MOD,
      LIBRARY;
   }
}
