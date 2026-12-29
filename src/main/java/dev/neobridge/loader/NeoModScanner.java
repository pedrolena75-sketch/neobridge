package dev.neobridge.loader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.jar.Attributes.Name;
import java.util.zip.ZipEntry;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

public final class NeoModScanner {
   public static final String MODS_TOML = "META-INF/neoforge.mods.toml";
   private static final String MOD_DESC = "Lnet/neoforged/fml/common/Mod;";
   private static final String SUBSCRIBER_DESC = "Lnet/neoforged/fml/common/EventBusSubscriber;";

   private NeoModScanner() {
   }

   public static ScannedJar scan(Path jarPath) throws IOException {
      ScannedJar var39;
      try (JarFile jar = new JarFile(jarPath.toFile())) {
         ZipEntry tomlEntry = jar.getEntry("META-INF/neoforge.mods.toml");
         if (tomlEntry == null) {
            return null;
         }

         // um fabric.mod.json ao lado nao o tira daqui: quem poe o jar numa destas pastas quer a versao NeoForge, e ha mods
         // (JourneyMap) que so o trazem para avisar do carregador errado. Se o Fabric ja tiver o mesmo mod, fica esse (isDuplicate)
         String jarVersion = "0.0.0";
         Manifest manifest = jar.getManifest();
         if (manifest != null) {
            String v = manifest.getMainAttributes().getValue(Name.IMPLEMENTATION_VERSION);
            if (v != null) {
               jarVersion = v;
            }
         }

         Map<String, Object> toml;
         try (InputStream in = jar.getInputStream(tomlEntry)) {
            toml = Toml.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
         }

         List<ScannedJar.ModInfo> mods = new ArrayList<>();

         for (Map<String, Object> mod : Toml.tables(toml, "mods")) {
            String id = String.valueOf(mod.get("modId"));
            String version = String.valueOf(mod.getOrDefault("version", "0.0.0")).replace("${file.jarVersion}", jarVersion);
            String name = String.valueOf(mod.getOrDefault("displayName", id));
            String desc = String.valueOf(mod.getOrDefault("description", "")).trim();
            mods.add(new ScannedJar.ModInfo(id, version, name, desc));
         }

         if (mods.isEmpty()) {
            return null;
         }

         List<String> mixins = new ArrayList<>();

         for (Map<String, Object> mixin : Toml.tables(toml, "mixins")) {
            Object cfg = mixin.get("config");
            if (cfg != null) {
               mixins.add(cfg.toString());
            }
         }

         // a forma antiga, que o NeoForge ainda aceita: "MixinConfigs" no MANIFEST. O CodeChickenLib, o Brandon's Core e o
         // Draconic declaram assim os seus mixins, que ficavam por aplicar.
         String fromManifest = manifest == null ? null : manifest.getMainAttributes().getValue("MixinConfigs");
         if (fromManifest != null) {
            for (String cfg : fromManifest.split(",")) {
               if (!cfg.isBlank() && !mixins.contains(cfg.trim())) {
                  mixins.add(cfg.trim());
               }
            }
         }

         List<ScannedJar.ModClass> modClasses = new ArrayList<>();
         List<ScannedJar.Subscriber> subscribers = new ArrayList<>();
         boolean hasResources = false;
         Enumeration<JarEntry> entries = jar.entries();

         while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            String name = entry.getName();
            if (name.startsWith("assets/") || name.startsWith("data/")) {
               hasResources = true;
            }

            if (name.endsWith(".class") && !name.startsWith("META-INF/")) {
               try (InputStream in = jar.getInputStream(entry)) {
                  scanClass(in.readAllBytes(), modClasses, subscribers);
               }
            }
         }

         boolean hasAT = jar.getEntry("META-INF/accesstransformer.cfg") != null || !Toml.tables(toml, "accessTransformers").isEmpty();
         boolean hasJiJ = jar.getEntry("META-INF/jarjar/metadata.json") != null;
         var39 = new ScannedJar(jarPath, mods, modClasses, subscribers, mixins, hasAT, hasJiJ, hasResources);
      }

      return var39;
   }

   private static void scanClass(byte[] bytes, List<ScannedJar.ModClass> modClasses, List<ScannedJar.Subscriber> subscribers) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 7);
      if (node.visibleAnnotations != null) {
         String className = node.name.replace('/', '.');

         for (AnnotationNode ann : node.visibleAnnotations) {
            if ("Lnet/neoforged/fml/common/Mod;".equals(ann.desc)) {
               modClasses.add(new ScannedJar.ModClass(className, (String)value(ann, "value", ""), dists(value(ann, "dist", null))));
            } else if ("Lnet/neoforged/fml/common/EventBusSubscriber;".equals(ann.desc)) {
               // sem "bus": o NeoForge recente escolhe o bus pelo tipo de cada evento (IModBusEvent -> bus do mod)
               String busName = value(ann, "bus", null) instanceof String[] arr ? arr[1] : "AUTO";
               subscribers.add(new ScannedJar.Subscriber(className, (String)value(ann, "modid", ""), busName, dists(value(ann, "value", null))));
            }
         }
      }
   }

   private static Object value(AnnotationNode ann, String key, Object def) {
      if (ann.values == null) {
         return def;
      } else {
         for (int i = 0; i + 1 < ann.values.size(); i += 2) {
            if (key.equals(ann.values.get(i))) {
               return ann.values.get(i + 1);
            }
         }

         return def;
      }
   }

   private static Set<String> dists(Object raw) {
      Set<String> out = new LinkedHashSet<>();
      if (raw instanceof List) {
         for (Object o : (List)raw) {
            if (o instanceof String[] arr) {
               out.add(arr[1]);
            }
         }
      }

      return out;
   }
}
