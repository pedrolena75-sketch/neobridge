package dev.neobridge.loader;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Toml {
   private final String s;
   private int p;

   private Toml(String s) {
      this.s = s;
   }

   public static Map<String, Object> parse(String text) {
      return new Toml(withoutBom(text)).parseDocument();
   }

   /** Alguns editores (o Bloco de Notas) poem uma marca invisivel no inicio do ficheiro, e os leitores tomam-na por parte da primeira chave. */
   public static String withoutBom(String text) {
      return text.startsWith("\uFEFF") ? text.substring(1) : text;
   }

   public static Object get(Map<String, Object> root, String dottedPath) {
      return get(root, List.of(dottedPath.split("\\.")));
   }

   /** Por partes, porque ha chaves com pontos la dentro. */
   public static Object get(Map<String, Object> root, List<String> path) {
      Object cur = root;

      for (String part : path) {
         if (cur instanceof List<?> list && !list.isEmpty()) {
            cur = list.get(list.size() - 1);
         }

         if (!(cur instanceof Map<?, ?> map)) {
            return null;
         }

         cur = map.get(part);
      }

      return cur;
   }

   public static List<Map<String, Object>> tables(Map<String, Object> root, String key) {
      Object v = root.get(key);
      if (v instanceof List<?> list) {
         List<Map<String, Object>> out = new ArrayList<>();

         for (Object o : list) {
            if (o instanceof Map<?, ?> m) {
               out.add((Map<String, Object>)m);
            }
         }

         return out;
      } else {
         return v instanceof Map<?, ?> m ? List.of((Map<String, Object>)m) : List.of();
      }
   }

   private Map<String, Object> parseDocument() {
      Map<String, Object> root = new LinkedHashMap<>();
      Map<String, Object> cur = root;

      do {
         this.skipBlank(true);
         if (this.eof()) {
            return root;
         }

         if (this.peek() == '[') {
            if (this.peekAt(1) == '[') {
               this.p += 2;
               List<String> key = this.parseKey();
               this.expect(']');
               this.expect(']');
               cur = appendArrayTable(root, key);
            } else {
               this.p++;
               List<String> key = this.parseKey();
               this.expect(']');
               cur = table(root, key);
            }
         } else {
            List<String> key = this.parseKey();
            this.skipBlank(false);
            this.expect('=');
            this.skipBlank(false);
            Object value = this.parseValue();
            put(cur, key, value);
         }

         this.skipBlank(false);
      } while (this.eof() || this.peek() == '\n' || this.peek() == '\r');

      throw this.error("Esperado fim de linha");
   }

   private List<String> parseKey() {
      List<String> parts = new ArrayList<>();

      while (true) {
         this.skipBlank(false);
         char c = this.peek();
         if (c == '"') {
            parts.add(this.parseBasicString());
         } else if (c == '\'') {
            parts.add(this.parseLiteralString());
         } else {
            int start = this.p;

            while (!this.eof() && (Character.isLetterOrDigit(this.peek()) || this.peek() == '_' || this.peek() == '-')) {
               this.p++;
            }

            if (start == this.p) {
               throw this.error("Chave invalida");
            }

            parts.add(this.s.substring(start, this.p));
         }

         this.skipBlank(false);
         if (this.eof() || this.peek() != '.') {
            return parts;
         }

         this.p++;
      }
   }

   private Object parseValue() {
      if (this.s.startsWith("\"\"\"", this.p)) {
         return this.parseMultilineBasic();
      } else if (this.s.startsWith("'''", this.p)) {
         return this.parseMultilineLiteral();
      } else {
         char c = this.peek();
         if (c == '"') {
            return this.parseBasicString();
         } else if (c == '\'') {
            return this.parseLiteralString();
         } else if (c == '[') {
            return this.parseArray();
         } else if (c == '{') {
            return this.parseInlineTable();
         } else if (this.s.startsWith("true", this.p)) {
            this.p += 4;
            return Boolean.TRUE;
         } else if (this.s.startsWith("false", this.p)) {
            this.p += 5;
            return Boolean.FALSE;
         } else {
            int start = this.p;

            while (!this.eof() && ",]}#\n\r".indexOf(this.peek()) < 0) {
               this.p++;
            }

            String raw = this.s.substring(start, this.p).trim();
            if (raw.isEmpty()) {
               throw this.error("Valor vazio");
            } else {
               String num = raw.replace("_", "");

               try {
                  return num.startsWith("0x") ? Long.parseLong(num.substring(2), 16) : Long.parseLong(num);
               } catch (NumberFormatException var7) {
                  try {
                     return Double.parseDouble(num);
                  } catch (NumberFormatException var6) {
                     return raw;
                  }
               }
            }
         }
      }
   }

   private List<Object> parseArray() {
      this.expect('[');
      List<Object> out = new ArrayList<>();

      while (true) {
         this.skipBlank(true);
         if (this.peek() == ']') {
            this.p++;
            return out;
         }

         out.add(this.parseValue());
         this.skipBlank(true);
         if (this.peek() == ',') {
            this.p++;
         } else if (this.peek() != ']') {
            throw this.error("Esperado ',' ou ']'");
         }
      }
   }

   private Map<String, Object> parseInlineTable() {
      this.expect('{');
      Map<String, Object> out = new LinkedHashMap<>();
      this.skipBlank(false);
      if (this.peek() == '}') {
         this.p++;
         return out;
      } else {
         while (true) {
            List<String> key = this.parseKey();
            this.expect('=');
            this.skipBlank(false);
            put(out, key, this.parseValue());
            this.skipBlank(false);
            if (this.peek() != ',') {
               this.expect('}');
               return out;
            }

            this.p++;
         }
      }
   }

   private String parseBasicString() {
      this.expect('"');
      int start = this.p;
      StringBuilder sb = new StringBuilder();

      while (!this.eof() && this.peek() != '\n') {
         char c = this.s.charAt(this.p++);
         if (c == '"') {
            return sb.toString();
         }

         if (c == '\\') {
            this.appendEscape(sb);
         } else {
            sb.append(c);
         }
      }

      this.p = start;
      throw this.error("String nao terminada");
   }

   private String parseLiteralString() {
      this.expect('\'');
      int end = this.s.indexOf(39, this.p);
      if (end < 0) {
         throw this.error("String nao terminada");
      } else {
         String out = this.s.substring(this.p, end);
         this.p = end + 1;
         return out;
      }
   }

   private String parseMultilineBasic() {
      this.p += 3;
      this.skipFirstNewline();
      StringBuilder sb = new StringBuilder();

      while (!this.eof()) {
         if (this.s.startsWith("\"\"\"", this.p)) {
            this.p += 3;
            return sb.toString();
         }

         char c = this.s.charAt(this.p++);
         if (c == '\\') {
            if (this.peek() != '\n' && this.peek() != '\r' && this.peek() != ' ' && this.peek() != '\t') {
               this.appendEscape(sb);
            } else {
               while (!this.eof() && Character.isWhitespace(this.peek())) {
                  this.p++;
               }
            }
         } else {
            sb.append(c);
         }
      }

      throw this.error("String nao terminada");
   }

   private String parseMultilineLiteral() {
      this.p += 3;
      this.skipFirstNewline();
      int end = this.s.indexOf("'''", this.p);
      if (end < 0) {
         throw this.error("String nao terminada");
      } else {
         String out = this.s.substring(this.p, end);
         this.p = end + 3;
         return out;
      }
   }

   private void appendEscape(StringBuilder sb) {
      char e = this.s.charAt(this.p++);
      switch (e) {
         case '"':
            sb.append('"');
            break;
         case 'U':
            sb.appendCodePoint(Integer.parseInt(this.s.substring(this.p, this.p + 8), 16));
            this.p += 8;
            break;
         case '\\':
            sb.append('\\');
            break;
         case 'b':
            sb.append('\b');
            break;
         case 'f':
            sb.append('\f');
            break;
         case 'n':
            sb.append('\n');
            break;
         case 'r':
            sb.append('\r');
            break;
         case 't':
            sb.append('\t');
            break;
         case 'u':
            sb.append((char)Integer.parseInt(this.s.substring(this.p, this.p + 4), 16));
            this.p += 4;
            break;
         default:
            throw this.error("Escape invalido: \\" + e);
      }
   }

   private void skipFirstNewline() {
      if (this.s.startsWith("\r\n", this.p)) {
         this.p += 2;
      } else if (!this.eof() && this.peek() == '\n') {
         this.p++;
      }
   }

   private void skipBlank(boolean newlines) {
      while (!this.eof()) {
         char c = this.peek();
         if (c == ' ' || c == '\t' || newlines && (c == '\n' || c == '\r')) {
            this.p++;
         } else {
            if (c == '#') {
               while (!this.eof() && this.peek() != '\n') {
                  this.p++;
               }
               continue;
            }
            break;
         }
      }
   }

   private static Map<String, Object> table(Map<String, Object> root, List<String> key) {
      Map<String, Object> cur = root;

      for (String part : key) {
         Object o = cur.get(part);
         if (o == null) {
            Map<String, Object> next = new LinkedHashMap<>();
            cur.put(part, next);
            cur = next;
         } else if (o instanceof List<?> list && !list.isEmpty() && list.get(list.size() - 1) instanceof Map<?, ?> m) {
            cur = (Map<String, Object>)m;
         } else {
            if (!(o instanceof Map<?, ?> m)) {
               throw new IllegalStateException("Chave '" + part + "' ja definida como valor");
            }

            cur = (Map<String, Object>)m;
         }
      }

      return cur;
   }

   private static Map<String, Object> appendArrayTable(Map<String, Object> root, List<String> key) {
      Map<String, Object> parent = table(root, key.subList(0, key.size() - 1));
      String last = key.get(key.size() - 1);
      List<Object> list = (List<Object>)parent.computeIfAbsent(last, k -> new ArrayList());
      Map<String, Object> next = new LinkedHashMap<>();
      list.add(next);
      return next;
   }

   private static void put(Map<String, Object> map, List<String> key, Object value) {
      table(map, key.subList(0, key.size() - 1)).put(key.get(key.size() - 1), value);
   }

   private boolean eof() {
      return this.p >= this.s.length();
   }

   private char peek() {
      return this.eof() ? '\u0000' : this.s.charAt(this.p);
   }

   private char peekAt(int offset) {
      return this.p + offset < this.s.length() ? this.s.charAt(this.p + offset) : '\u0000';
   }

   private void expect(char c) {
      this.skipBlank(false);
      if (this.peek() != c) {
         throw this.error("Esperado '" + c + "'");
      } else {
         this.p++;
      }
   }

   private IllegalArgumentException error(String msg) {
      int line = 1;

      for (int i = 0; i < Math.min(this.p, this.s.length()); i++) {
         if (this.s.charAt(i) == '\n') {
            line++;
         }
      }

      return new IllegalArgumentException(msg + " (linha " + line + ")");
   }
}
