package dev.neobridge.config;

import dev.neobridge.loader.Toml;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ConfigIO {
   private ConfigIO() {
   }

   public static void loadOrCreate(ModConfigSpec spec, Path file) throws IOException {
      if (Files.exists(file)) {
         Map<String, Object> toml = Toml.parse(Files.readString(file, StandardCharsets.UTF_8));
         load(spec, toml);
      }

      Files.createDirectories(file.getParent());
      Files.writeString(file, write(spec), StandardCharsets.UTF_8);
   }

   public static void load(ModConfigSpec spec, Map<String, Object> toml) {
      for (ModConfigSpec.ConfigValue<?> value : spec.neobridge$values()) {
         Object raw = Toml.get(toml, value.getPath());
         if (raw != null && !value.neobridge$load(integers(raw))) {
            value.neobridge$load(raw);
         }
      }
   }

   /** Como o NightConfig do NeoForge: um numero que cabe num Integer e Integer, tambem dentro das listas. */
   private static Object integers(Object raw) {
      if (raw instanceof Long l && l == l.intValue()) {
         return l.intValue();
      }

      return raw instanceof List<?> list ? list.stream().map(ConfigIO::integers).toList() : raw;
   }

   public static String write(ModConfigSpec spec) {
      Map<List<String>, List<ModConfigSpec.ConfigValue<?>>> sections = new LinkedHashMap<>();
      sections.put(List.of(), new ArrayList<>());

      for (ModConfigSpec.ConfigValue<?> value : spec.neobridge$values()) {
         List<String> path = value.getPath();
         sections.computeIfAbsent(path.subList(0, path.size() - 1), k -> new ArrayList<>()).add(value);
      }

      StringBuilder sb = new StringBuilder();

      for (Entry<List<String>, List<ModConfigSpec.ConfigValue<?>>> section : sections.entrySet()) {
         if (!section.getKey().isEmpty()) {
            if (!sb.isEmpty()) {
               sb.append('\n');
            }

            sb.append('[').append(String.join(".", section.getKey().stream().map(ConfigIO::key).toList())).append("]\n");
         }

         for (ModConfigSpec.ConfigValue<?> value : section.getValue()) {
            String comment = value.neobridge$comment();
            if (comment != null) {
               for (String line : comment.split("\n")) {
                  sb.append("# ").append(line).append('\n');
               }
            }

            List<String> path = value.getPath();
            sb.append(key(path.get(path.size() - 1))).append(" = ").append(literal(value.getRaw())).append('\n');
         }
      }

      return sb.toString();
   }

   private static String key(String k) {
      return k.matches("[A-Za-z0-9_-]+") ? k : quote(k);
   }

   static String literal(Object v) {
      if (v instanceof String s) {
         return quote(s);
      } else if (v instanceof Enum<?> e) {
         return quote(e.name());
      } else if (v instanceof Boolean || v instanceof Integer || v instanceof Long) {
         return v.toString();
      } else if (v instanceof Number n) {
         String s = String.format(Locale.ROOT, "%s", n.doubleValue());
         return !s.contains(".") && !s.contains("E") && !s.contains("Infinity") && !s.contains("NaN") ? s + ".0" : s;
      } else if (!(v instanceof List<?> list)) {
         return quote(String.valueOf(v));
      } else {
         List<String> parts = new ArrayList<>();

         for (Object o : list) {
            parts.add(literal(o));
         }

         return "[" + String.join(", ", parts) + "]";
      }
   }

   private static String quote(String s) {
      StringBuilder sb = new StringBuilder("\"");

      for (char c : s.toCharArray()) {
         switch (c) {
            case '\t':
               sb.append("\\t");
               break;
            case '\n':
               sb.append("\\n");
               break;
            case '\r':
               sb.append("\\r");
               break;
            case '"':
               sb.append("\\\"");
               break;
            case '\\':
               sb.append("\\\\");
               break;
            default:
               sb.append(c);
         }
      }

      return sb.append('"').toString();
   }
}
