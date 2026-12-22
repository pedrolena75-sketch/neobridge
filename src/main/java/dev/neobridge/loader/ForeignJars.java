package dev.neobridge.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.jar.Attributes.Name;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Jars que o NeoBridge nao traduz, com o que fazer em cada caso, em vez de falharem a meio do arranque ou de
 * desaparecerem sem explicacao: mods Forge (so META-INF/mods.toml: usam a API net.minecraftforge, que nao e a do
 * NeoForge), mods NeoForge feitos para outra versao do Minecraft, mods Fabric postos em neoforge-mods/ e instaladores.
 */
final class ForeignJars {
   private static final Pattern RANGE = Pattern.compile("[\\[(]([^\\])]*)[\\])]");
   private static final Pattern VERSION = Pattern.compile("\\d+(\\.\\d+)*");

   private ForeignJars() {
   }

   /** Os mods do jar que ficam de fora e porque; sem mods (instaladores, copias repetidas) so se avisa no log. */
   record Verdict(List<ScannedJar.ModInfo> mods, String reason) {
   }

   static String minecraft() {
      return FabricLoader.getInstance().getModContainer("minecraft").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("1.21.1");
   }

   /** Jar que nao e um mod NeoForge para o Fabric (o NeoModScanner recusou-o): o que e, ou null se nao for nada conhecido. */
   static Verdict classify(Path file) {
      try (JarFile jar = new JarFile(file.toFile())) {
         if (jar.getEntry("install_profile.json") != null) {
            return new Verdict(List.of(), "e um instalador (do NeoForge ou do Forge), nao um mod: o NeoBridge nao precisa dele e pode sair desta pasta");
         }

         ZipEntry fabricJson = jar.getEntry("fabric.mod.json");
         if (fabricJson != null) {
            JsonObject json = json(jar, fabricJson).getAsJsonObject();
            String id = json.has("id") ? json.get("id").getAsString() : file.getFileName().toString();
            String name = json.has("name") ? json.get("name").getAsString() : id;
            String version = json.has("version") ? json.get("version").getAsString() : "?";
            ScannedJar.ModInfo info = new ScannedJar.ModInfo(id, version, name, "");
            // de outra versao do Minecraft (o Babric e o Better Than Adventure sao do Beta 1.7.3): nem no mods/ servia
            List<String> wanted = fabricMinecraft(json);
            if (!wanted.isEmpty() && !fabricAccepts(wanted)) {
               String mc = String.join(" ou ", wanted);
               boolean beta = mc.contains("beta") || mc.contains("b1.") || json.has("depends") && json.getAsJsonObject("depends").has("bta");
               return new Verdict(
                  List.of(info),
                  "e um mod Fabric para o Minecraft " + mc + (beta ? " (Babric ou Better Than Adventure, do Minecraft Beta 1.7.3)" : "")
                     + ": o codigo do jogo e outro e nao funciona no " + minecraft() + ". Na pasta mods/ o Fabric nem arrancava"
               );
            }

            if (FabricLoader.getInstance().isModLoaded(id)) {
               return new Verdict(List.of(), "e o mod Fabric " + id + ", que o Fabric ja carrega da pasta mods/; esta copia nao faz falta");
            }

            return new Verdict(List.of(info), "e um mod Fabric: tem de ir para a pasta mods/, onde o Fabric o carrega");
         }

         ZipEntry quiltJson = jar.getEntry("quilt.mod.json");
         if (quiltJson != null) {
            JsonObject loader = json(jar, quiltJson).getAsJsonObject().getAsJsonObject("quilt_loader");
            String id = loader != null && loader.has("id") ? loader.get("id").getAsString() : fileInfo(file).modId();
            String version = loader != null && loader.has("version") ? loader.get("version").getAsString() : "?";
            JsonObject metadata = loader == null ? null : loader.getAsJsonObject("metadata");
            String name = metadata != null && metadata.has("name") ? metadata.get("name").getAsString() : id;
            return new Verdict(
               List.of(new ScannedJar.ModInfo(id, version, name, "")),
               "e um mod so de Quilt: o Fabric Loader nao carrega mods Quilt. Procura a versao Fabric deste mod"
            );
         }

         ZipEntry liteJson = jar.getEntry("litemod.json");
         if (liteJson != null) {
            JsonObject lite = json(jar, liteJson).getAsJsonObject();
            String name = lite.has("name") ? lite.get("name").getAsString() : fileInfo(file).displayName();
            String mc = lite.has("mcversion") ? lite.get("mcversion").getAsString() : null;
            return new Verdict(
               List.of(new ScannedJar.ModInfo(name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"), lite.has("version") ? lite.get("version").getAsString() : "?", name, "")),
               "e um mod LiteLoader" + (mc == null ? "" : " (para o Minecraft " + mc + ")") + ": o LiteLoader acabou no Minecraft 1.12.2 e os seus mods nao funcionam no "
                  + minecraft()
            );
         }

         ZipEntry modsToml = jar.getEntry("META-INF/mods.toml");
         ZipEntry mcmodInfo = jar.getEntry("mcmod.info");
         if (modsToml == null && mcmodInfo != null) {
            // o mcmod.info dos mods Forge ate ao 1.12.2: uma lista, ou {"modList": [...]}
            JsonElement root = json(jar, mcmodInfo);
            JsonArray list = root.isJsonArray() ? root.getAsJsonArray() : root.getAsJsonObject().getAsJsonArray("modList");
            JsonObject first = list != null && !list.isEmpty() ? list.get(0).getAsJsonObject() : new JsonObject();
            ScannedJar.ModInfo fallback = fileInfo(file);
            String mc = first.has("mcversion") ? first.get("mcversion").getAsString() : null;
            return new Verdict(
               List.of(new ScannedJar.ModInfo(
                  first.has("modid") ? first.get("modid").getAsString() : fallback.modId(),
                  first.has("version") ? first.get("version").getAsString() : "?",
                  first.has("name") ? first.get("name").getAsString() : fallback.displayName(),
                  ""
               )),
               "e um mod Forge antigo" + (mc == null ? " (Minecraft 1.12.2 ou anterior)" : " (para o Minecraft " + mc + ")")
                  + ": e de uma versao do Minecraft com outro codigo e nao funciona no " + minecraft()
            );
         }

         if (modsToml == null && isAgent(jar.getManifest())) {
            return new Verdict(
               List.of(fileInfo(file)),
               "e um java agent, nao um mod: um java agent carrega-se com -javaagent nos argumentos da JVM do launcher, nao por uma pasta de mods"
            );
         }

         if (modsToml == null && jar.stream().anyMatch(e -> e.getName().matches("mod_[^/]+\\.class"))) {
            return new Verdict(
               List.of(fileInfo(file)), "e um mod do ModLoader antigo (Minecraft Beta ou 1.x dos primeiros): nao funciona no " + minecraft()
            );
         }

         if (modsToml == null) {
            return null;
         }

         Map<String, Object> toml = toml(jar, modsToml);
         List<ScannedJar.ModInfo> mods = mods(jar, toml);
         if (mods.isEmpty()) {
            return null;
         }

         String range = minecraftRange(toml, mods);
         String madeFor = range == null ? "" : " (feito para o Minecraft " + describe(range) + ")";
         // os mods NeoForge de antes do 1.20.5 ainda usavam META-INF/mods.toml
         String reason = dependsOn(toml, "neoforge")
            ? "e um mod NeoForge antigo" + madeFor + ": o NeoBridge traduz mods NeoForge " + minecraft() + ". Procura a versao " + minecraft() + " deste mod"
            : "e um mod Forge" + madeFor + " que o NeoBridge nao conseguiu traduzir. Procura a versao NeoForge " + minecraft()
               + " ou a versao Fabric deste mod";
         return new Verdict(mods, reason);
      } catch (Exception e) {
         dev.neobridge.NeoBridge.LOG.debug("Nao foi possivel ler {}", file.getFileName(), e);
         return null;
      }
   }

   /**
    * Mod NeoForge feito para outra versao do Minecraft, pelo versionRange da dependencia "minecraft" (as APIs mudam entre
    * versoes e falharia a meio do arranque). Null se serve para esta versao ou se o intervalo nao se deixa ler.
    */
   static Verdict otherMinecraft(Path file) {
      try (JarFile jar = new JarFile(file.toFile())) {
         ZipEntry entry = jar.getEntry(NeoModScanner.MODS_TOML);
         if (entry == null || jar.getEntry("fabric.mod.json") != null) {
            return null;
         }

         Map<String, Object> toml = toml(jar, entry);
         List<ScannedJar.ModInfo> mods = mods(jar, toml);
         String range = minecraftRange(toml, mods);
         // o 1.21.1 so corrigiu um erro do 1.21: os mods do 1.21 tambem servem
         String base = minecraft().replaceFirst("^(\\d+\\.\\d+)\\.\\d+$", "$1");
         if (range == null || includes(range, minecraft()) != Boolean.FALSE || includes(range, base) != Boolean.FALSE) {
            return null;
         }

         return new Verdict(
            mods, "foi feito para o Minecraft " + describe(range) + ", nao para o " + minecraft() + ": as APIs mudam entre versoes. Procura a versao " + minecraft() + " deste mod"
         );
      } catch (Exception e) {
         dev.neobridge.NeoBridge.LOG.debug("Nao foi possivel ler {}", file.getFileName(), e);
         return null;
      }
   }

   /**
    * O jar do mods/ (sem fabric.mod.json) e de outro carregador que vale a pena explicar? Os mods NeoForge vao a parte;
    * o resto que o Fabric ignora sem dizer nada (Forge, Quilt, LiteLoader, java agents, ModLoader) passa por classify.
    */
   static boolean looksForeign(java.util.zip.ZipFile zip) {
      try {
         if (zip.getEntry("META-INF/mods.toml") != null || zip.getEntry("quilt.mod.json") != null || zip.getEntry("litemod.json") != null
            || zip.getEntry("mcmod.info") != null) {
            return true;
         }

         ZipEntry manifest = zip.getEntry(JarFile.MANIFEST_NAME);
         if (manifest != null) {
            try (InputStream in = zip.getInputStream(manifest)) {
               if (isAgent(new Manifest(in))) {
                  return true;
               }
            }
         }

         return zip.stream().anyMatch(e -> e.getName().matches("mod_[^/]+\\.class"));
      } catch (IOException | RuntimeException e) {
         return false;
      }
   }

   private static boolean isAgent(Manifest manifest) {
      if (manifest == null) {
         return false;
      }

      java.util.jar.Attributes main = manifest.getMainAttributes();
      return main.getValue("Premain-Class") != null || main.getValue("Agent-Class") != null || main.getValue("Launcher-Agent-Class") != null;
   }

   /** Para jars sem metadados: o nome do ficheiro. */
   private static ScannedJar.ModInfo fileInfo(Path file) {
      String name = file.getFileName().toString().replaceAll("\\.(jar|litemod)$", "");
      return new ScannedJar.ModInfo(name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"), "?", name, "");
   }

   private static JsonElement json(JarFile jar, ZipEntry entry) throws IOException {
      try (InputStream in = jar.getInputStream(entry)) {
         return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
      }
   }

   /** As versoes do Minecraft que um fabric.mod.json aceita ("depends": {"minecraft": "..." ou [...]}). */
   private static List<String> fabricMinecraft(JsonObject json) {
      List<String> out = new ArrayList<>();
      JsonElement mc = json.has("depends") && json.get("depends").isJsonObject() ? json.getAsJsonObject("depends").get("minecraft") : null;
      if (mc != null && mc.isJsonPrimitive()) {
         out.add(mc.getAsString());
      } else if (mc != null && mc.isJsonArray()) {
         mc.getAsJsonArray().forEach(e -> out.add(e.getAsString()));
      }

      return out;
   }

   /** Com o proprio verificador de versoes do Fabric; o que nao se deixar ler conta como aceite. */
   private static boolean fabricAccepts(List<String> predicates) {
      net.fabricmc.loader.api.Version current = FabricLoader.getInstance().getModContainer("minecraft").map(c -> c.getMetadata().getVersion()).orElse(null);
      if (current == null) {
         return true;
      }

      for (String predicate : predicates) {
         try {
            if (net.fabricmc.loader.api.metadata.version.VersionPredicate.parse(predicate).test(current)) {
               return true;
            }
         } catch (Exception e) {
            return true;
         }
      }

      return false;
   }

   private static Map<String, Object> toml(JarFile jar, ZipEntry entry) throws IOException {
      try (InputStream in = jar.getInputStream(entry)) {
         return Toml.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
      }
   }

   private static List<ScannedJar.ModInfo> mods(JarFile jar, Map<String, Object> toml) throws IOException {
      Manifest manifest = jar.getManifest();
      String jarVersion = manifest == null ? null : manifest.getMainAttributes().getValue(Name.IMPLEMENTATION_VERSION);
      List<ScannedJar.ModInfo> mods = new ArrayList<>();
      for (Map<String, Object> mod : Toml.tables(toml, "mods")) {
         String id = String.valueOf(mod.get("modId"));
         String version = String.valueOf(mod.getOrDefault("version", "?")).replace("${file.jarVersion}", jarVersion == null ? "?" : jarVersion);
         mods.add(new ScannedJar.ModInfo(id, version, String.valueOf(mod.getOrDefault("displayName", id)), ""));
      }

      return mods;
   }

   /** O versionRange da dependencia obrigatoria "minecraft" do primeiro mod que a declara. */
   private static String minecraftRange(Map<String, Object> toml, List<ScannedJar.ModInfo> mods) {
      for (ScannedJar.ModInfo mod : mods) {
         for (Map<String, Object> dep : dependencies(toml, mod.modId())) {
            Object type = dep.get("type");
            boolean required = type == null ? !Boolean.FALSE.equals(dep.get("mandatory")) : "required".equalsIgnoreCase(type.toString());
            if ("minecraft".equals(dep.get("modId")) && required && dep.get("versionRange") != null) {
               return dep.get("versionRange").toString();
            }
         }
      }

      return null;
   }

   private static boolean dependsOn(Map<String, Object> toml, String modId) {
      if (toml.get("dependencies") instanceof Map<?, ?> all) {
         for (Object id : all.keySet()) {
            for (Map<String, Object> dep : dependencies(toml, id.toString())) {
               if (modId.equals(dep.get("modId"))) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @SuppressWarnings("unchecked")
   private static List<Map<String, Object>> dependencies(Map<String, Object> toml, String modId) {
      return toml.get("dependencies") instanceof Map<?, ?> all ? Toml.tables((Map<String, Object>)all, modId) : List.of();
   }

   /**
    * O intervalo (sintaxe Maven, como no FML: "[1.21,1.21.2)", "[1.21.1]", unioes separadas por virgulas) inclui a
    * versao? Null se nao se deixa ler; uma versao sem parenteses e so a recomendada, e o FML aceita qualquer uma.
    */
   static Boolean includes(String range, String version) {
      String r = range.replace(" ", "");
      if (r.isEmpty() || r.equals("*")) {
         return true;
      }

      if (r.charAt(0) != '[' && r.charAt(0) != '(') {
         return VERSION.matcher(r).matches() ? Boolean.TRUE : null;
      }

      Matcher m = RANGE.matcher(r);
      int end = 0;
      while (m.find()) {
         if (m.start() != end && !(end > 0 && m.start() == end + 1 && r.charAt(end) == ',')) {
            return null;
         }

         end = m.end();
         String inner = m.group(1);
         int comma = inner.indexOf(',');
         if (comma < 0) {
            if (!VERSION.matcher(inner).matches()) {
               return null;
            }

            if (compare(version, inner) == 0) {
               return true;
            }

            continue;
         }

         String low = inner.substring(0, comma);
         String high = inner.substring(comma + 1);
         if (!low.isEmpty() && !VERSION.matcher(low).matches() || !high.isEmpty() && !VERSION.matcher(high).matches()) {
            return null;
         }

         boolean aboveLow = low.isEmpty() || (r.charAt(m.start()) == '[' ? compare(version, low) >= 0 : compare(version, low) > 0);
         boolean belowHigh = high.isEmpty() || (r.charAt(m.end() - 1) == ']' ? compare(version, high) <= 0 : compare(version, high) < 0);
         if (aboveLow && belowHigh) {
            return true;
         }
      }

      return end == r.length() ? Boolean.FALSE : null;
   }

   private static int compare(String a, String b) {
      String[] x = a.split("\\.");
      String[] y = b.split("\\.");
      for (int i = 0; i < Math.max(x.length, y.length); i++) {
         int c = Integer.compare(i < x.length ? number(x[i]) : 0, i < y.length ? number(y[i]) : 0);
         if (c != 0) {
            return c;
         }
      }

      return 0;
   }

   private static int number(String part) {
      int n = 0;
      for (int i = 0; i < part.length() && Character.isDigit(part.charAt(i)); i++) {
         n = n * 10 + part.charAt(i) - '0';
      }

      return n;
   }

   /** "[1.20.1,1.21)" -> "1.20.1"; "(,1.20.4]" -> "ate ao 1.20.4". */
   private static String describe(String range) {
      Matcher m = VERSION.matcher(range);
      if (!m.find()) {
         return range;
      }

      return range.replace(" ", "").matches("^[\\[(],.*") ? "ate ao " + m.group() : m.group();
   }
}
