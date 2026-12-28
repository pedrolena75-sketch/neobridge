package net.neoforged.neoforge.common;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.neoforged.fml.config.IConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class ModConfigSpec implements IConfigSpec {
   private final List<ModConfigSpec.ConfigValue<?>> values;

   private ModConfigSpec(List<ModConfigSpec.ConfigValue<?>> values) {
      this.values = values;
      values.forEach(v -> v.owner = this);
   }

   public List<ModConfigSpec.ConfigValue<?>> neobridge$values() {
      return Collections.unmodifiableList(this.values);
   }

   public boolean isLoaded() {
      return true;
   }

   public boolean isEmpty() {
      return this.values.isEmpty();
   }

   /** Grava os valores no ficheiro e dispara o ModConfigEvent.Reloading. */
   public void save() {
      dev.neobridge.config.ConfigWatcher.save(this);
   }

   /** Le os valores de uma config NightConfig e repoe os que faltam ou sao invalidos. */
   public void correct(CommentedConfig config) {
      this.neobridge$correct(config);
   }

   /** Arvore caminho -&gt; ValueSpec, usada por ecras de configuracao. */
   public UnmodifiableConfig getSpec() {
      Config spec = Config.inMemory();
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         spec.set(v.getPath(), v.getSpec());
      }

      return spec;
   }

   /** Arvore caminho -&gt; ConfigValue. */
   public UnmodifiableConfig getValues() {
      Config values = Config.inMemory();
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         values.set(v.getPath(), v);
      }

      return values;
   }

   /** Como {@link #correct}, devolvendo quantos valores foram repostos. */
   public int neobridge$correct(CommentedConfig config) {
      int fixed = 0;
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         Object raw = config.get(v.getPath());
         if (raw == null || !v.neobridge$load(raw)) {
            config.set(v.getPath(), v.getDefault() instanceof Enum<?> e ? e.name() : v.getDefault());
            if (v.neobridge$comment() != null) {
               config.setComment(v.getPath(), v.neobridge$comment());
            }

            fixed++;
         }
      }

      return fixed;
   }

   public boolean isCorrect(CommentedConfig config) {
      return this.values.stream().allMatch(v -> config.get(v.getPath()) != null);
   }

   public void setConfig(CommentedConfig config) {
      this.correct(config);
   }

   static Object parseEnum(Class<? extends Enum> type, String name) {
      for (Enum<?> c : type.getEnumConstants()) {
         if (c.name().equalsIgnoreCase(name)) {
            return c;
         }
      }

      return null;
   }

   private static String rangeComment(String comment, Object min, Object max) {
      String range = String.format(Locale.ROOT, "Intervalo: %s ~ %s", min, max);
      return comment == null ? range : comment + "\n" + range;
   }

   private static String enumComment(String comment, Enum<?> def) {
      StringBuilder sb = new StringBuilder("Valores permitidos: ");
      Enum<?>[] all = (Enum<?>[])def.getDeclaringClass().getEnumConstants();

      for (int i = 0; i < all.length; i++) {
         sb.append(i == 0 ? "" : ", ").append(all[i].name());
      }

      return comment == null ? sb.toString() : comment + "\n" + sb;
   }

   public static class BooleanValue extends ModConfigSpec.ConfigValue<Boolean> implements BooleanSupplier {
      BooleanValue(List<String> path, boolean def, String comment) {
         super(path, def, comment, raw -> raw instanceof Boolean b ? b : null);
      }

      @Override
      public boolean getAsBoolean() {
         return this.get();
      }

      public boolean isTrue() {
         return this.getAsBoolean();
      }

      public boolean isFalse() {
         return !this.getAsBoolean();
      }
   }

   public static class Builder {
      private final List<String> currentPath = new ArrayList<>();
      private final List<ModConfigSpec.ConfigValue<?>> values = new ArrayList<>();
      private String[] pendingComment;

      public ModConfigSpec.Builder comment(String comment) {
         this.pendingComment = new String[]{comment};
         return this;
      }

      public ModConfigSpec.Builder comment(String... comment) {
         this.pendingComment = comment;
         return this;
      }

      public ModConfigSpec.Builder translation(String translationKey) {
         return this;
      }

      public ModConfigSpec.Builder worldRestart() {
         return this;
      }

      public ModConfigSpec.Builder gameRestart() {
         return this;
      }

      public ModConfigSpec.Builder push(String path) {
         this.currentPath.addAll(split(path));
         this.pendingComment = null;
         return this;
      }

      public ModConfigSpec.Builder push(List<String> path) {
         this.currentPath.addAll(path);
         this.pendingComment = null;
         return this;
      }

      public ModConfigSpec.Builder pop() {
         return this.pop(1);
      }

      public ModConfigSpec.Builder pop(int count) {
         if (count > this.currentPath.size()) {
            throw new IllegalArgumentException("pop() alem da raiz");
         } else {
            for (int i = 0; i < count; i++) {
               this.currentPath.remove(this.currentPath.size() - 1);
            }

            return this;
         }
      }

      public <T> ModConfigSpec.ConfigValue<T> define(String path, T defaultValue) {
         return this.add(new ModConfigSpec.ConfigValue<>(this.fullPath(path), defaultValue, this.comment(), raw -> convertLike(raw, defaultValue)));
      }

      public <T> ModConfigSpec.ConfigValue<T> define(String path, T defaultValue, Predicate<Object> validator) {
         return this.add(
            new ModConfigSpec.ConfigValue<>(
               this.fullPath(path), defaultValue, this.comment(), raw -> validator.test(raw) ? convertLike(raw, defaultValue) : null
            )
         );
      }

      public <T> ModConfigSpec.ConfigValue<T> define(String path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
         return this.define(path, defaultSupplier.get(), validator);
      }

      public ModConfigSpec.BooleanValue define(String path, boolean defaultValue) {
         return this.add(new ModConfigSpec.BooleanValue(this.fullPath(path), defaultValue, this.comment()));
      }

      public ModConfigSpec.IntValue defineInRange(String path, int defaultValue, int min, int max) {
         return this.add(new ModConfigSpec.IntValue(this.fullPath(path), defaultValue, min, max, this.comment()));
      }

      public ModConfigSpec.LongValue defineInRange(String path, long defaultValue, long min, long max) {
         return this.add(new ModConfigSpec.LongValue(this.fullPath(path), defaultValue, min, max, this.comment()));
      }

      public ModConfigSpec.DoubleValue defineInRange(String path, double defaultValue, double min, double max) {
         return this.add(new ModConfigSpec.DoubleValue(this.fullPath(path), defaultValue, min, max, this.comment()));
      }

      public ModConfigSpec.BooleanValue define(String path, Supplier<Boolean> defaultSupplier) {
         return this.define(path, defaultSupplier.get().booleanValue());
      }

      public ModConfigSpec.IntValue defineInRange(String path, Supplier<Integer> defaultSupplier, int min, int max) {
         return this.defineInRange(path, defaultSupplier.get(), min, max);
      }

      public ModConfigSpec.LongValue defineInRange(String path, Supplier<Long> defaultSupplier, long min, long max) {
         return this.defineInRange(path, defaultSupplier.get(), min, max);
      }

      public ModConfigSpec.DoubleValue defineInRange(String path, Supplier<Double> defaultSupplier, double min, double max) {
         return this.defineInRange(path, defaultSupplier.get(), min, max);
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), null));
      }

      @SafeVarargs
      public final <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue, V... acceptableValues) {
         return this.defineEnum(path, defaultValue, Arrays.asList(acceptableValues));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue, Collection<V> acceptableValues) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), acceptableValues::contains));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue, Predicate<Object> validator) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), validator));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, Supplier<V> defaultSupplier, Predicate<Object> validator, Class<V> clazz) {
         return this.defineEnum(path, defaultSupplier.get(), validator);
      }

      public <T> ModConfigSpec.ConfigValue<T> defineInList(String path, T defaultValue, Collection<? extends T> acceptableValues) {
         return this.define(path, defaultValue, acceptableValues::contains);
      }

      public <T> ModConfigSpec.ConfigValue<T> defineInList(String path, Supplier<T> defaultSupplier, Collection<? extends T> acceptableValues) {
         return this.defineInList(path, defaultSupplier.get(), acceptableValues);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         String path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
         return this.defineListAllowEmpty(path, defaultValue, elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultValue, elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultValue, elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, List<? extends T> defaultValue, Predicate<Object> elementValidator
      ) {
         Function<Object, List<? extends T>> converter = raw -> {
            if (raw instanceof List<?> list) {
               for (Object o : list) {
                  if (!elementValidator.test(o)) {
                     return null;
                  }
               }

               return List.copyOf((Collection<? extends T>)list);
            } else {
               return null;
            }
         };
         return this.add(new ModConfigSpec.ConfigValue<>(this.fullPath(path), defaultValue, this.comment(), converter));
      }

      public <T> ModConfigSpec.ConfigValue<T> define(List<String> path, T defaultValue) {
         return this.add(new ModConfigSpec.ConfigValue<>(this.fullPath(path), defaultValue, this.comment(), raw -> convertLike(raw, defaultValue)));
      }

      public <T> ModConfigSpec.ConfigValue<T> define(List<String> path, T defaultValue, Predicate<Object> validator) {
         return this.add(
            new ModConfigSpec.ConfigValue<>(
               this.fullPath(path), defaultValue, this.comment(), raw -> validator.test(raw) ? convertLike(raw, defaultValue) : null
            )
         );
      }

      public <T> ModConfigSpec.ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
         return this.define(path, defaultSupplier.get(), validator);
      }

      public ModConfigSpec.BooleanValue define(List<String> path, boolean defaultValue) {
         return this.add(new ModConfigSpec.BooleanValue(this.fullPath(path), defaultValue, this.comment()));
      }

      public ModConfigSpec.IntValue defineInRange(List<String> path, int defaultValue, int min, int max) {
         return this.add(new ModConfigSpec.IntValue(this.fullPath(path), defaultValue, min, max, this.comment()));
      }

      public ModConfigSpec.LongValue defineInRange(List<String> path, long defaultValue, long min, long max) {
         return this.add(new ModConfigSpec.LongValue(this.fullPath(path), defaultValue, min, max, this.comment()));
      }

      public ModConfigSpec.DoubleValue defineInRange(List<String> path, double defaultValue, double min, double max) {
         return this.add(new ModConfigSpec.DoubleValue(this.fullPath(path), defaultValue, min, max, this.comment()));
      }

      public ModConfigSpec.BooleanValue define(List<String> path, Supplier<Boolean> defaultSupplier) {
         return this.define(path, defaultSupplier.get().booleanValue());
      }

      public ModConfigSpec.IntValue defineInRange(List<String> path, Supplier<Integer> defaultSupplier, int min, int max) {
         return this.defineInRange(path, defaultSupplier.get(), min, max);
      }

      public ModConfigSpec.LongValue defineInRange(List<String> path, Supplier<Long> defaultSupplier, long min, long max) {
         return this.defineInRange(path, defaultSupplier.get(), min, max);
      }

      public ModConfigSpec.DoubleValue defineInRange(List<String> path, Supplier<Double> defaultSupplier, double min, double max) {
         return this.defineInRange(path, defaultSupplier.get(), min, max);
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), null));
      }

      @SafeVarargs
      public final <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue, V... acceptableValues) {
         return this.defineEnum(path, defaultValue, Arrays.asList(acceptableValues));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue, Collection<V> acceptableValues) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), acceptableValues::contains));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue, Predicate<Object> validator) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), validator));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, Supplier<V> defaultSupplier, Predicate<Object> validator, Class<V> clazz) {
         return this.defineEnum(path, defaultSupplier.get(), validator);
      }

      public <T> ModConfigSpec.ConfigValue<T> defineInList(List<String> path, T defaultValue, Collection<? extends T> acceptableValues) {
         return this.define(path, defaultValue, acceptableValues::contains);
      }

      public <T> ModConfigSpec.ConfigValue<T> defineInList(List<String> path, Supplier<T> defaultSupplier, Collection<? extends T> acceptableValues) {
         return this.defineInList(path, defaultSupplier.get(), acceptableValues);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         List<String> path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         List<String> path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultSupplier.get(), elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
         return this.defineListAllowEmpty(path, defaultValue, elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         List<String> path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultValue, elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.defineListAllowEmpty(path, defaultValue, elementValidator);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator
      ) {
         Function<Object, List<? extends T>> converter = raw -> {
            if (raw instanceof List<?> list) {
               for (Object o : list) {
                  if (!elementValidator.test(o)) {
                     return null;
                  }
               }

               return List.copyOf((Collection<? extends T>)list);
            } else {
               return null;
            }
         };
         return this.add(new ModConfigSpec.ConfigValue<>(this.fullPath(path), defaultValue, this.comment(), converter));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), null));
      }

      @SafeVarargs
      public final <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod, V... acceptableValues) {
         return this.defineEnum(path, defaultValue, Arrays.asList(acceptableValues));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod, Collection<V> acceptableValues) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), acceptableValues::contains));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod, Predicate<Object> validator) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), validator));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(String path, Supplier<V> defaultSupplier, com.electronwill.nightconfig.core.EnumGetMethod getMethod, Predicate<Object> validator, Class<V> clazz) {
         return this.defineEnum(path, defaultSupplier.get(), validator);
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), null));
      }

      @SafeVarargs
      public final <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod, V... acceptableValues) {
         return this.defineEnum(path, defaultValue, Arrays.asList(acceptableValues));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod, Collection<V> acceptableValues) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), acceptableValues::contains));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, V defaultValue, com.electronwill.nightconfig.core.EnumGetMethod getMethod, Predicate<Object> validator) {
         return this.add(new ModConfigSpec.EnumValue<>(this.fullPath(path), defaultValue, this.comment(), validator));
      }

      public <V extends Enum<V>> ModConfigSpec.EnumValue<V> defineEnum(List<String> path, Supplier<V> defaultSupplier, com.electronwill.nightconfig.core.EnumGetMethod getMethod, Predicate<Object> validator, Class<V> clazz) {
         return this.defineEnum(path, defaultSupplier.get(), validator);
      }

      public <V extends Comparable<? super V>> ModConfigSpec.ConfigValue<V> defineInRange(String path, V defaultValue, V min, V max, Class<V> clazz) {
         ModConfigSpec.Range<V> range = new ModConfigSpec.Range<>(clazz, min, max);
         return this.define(path, defaultValue, raw -> range.test(convertLike(raw, defaultValue)));
      }

      public <V extends Comparable<? super V>> ModConfigSpec.ConfigValue<V> defineInRange(
         String path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz
      ) {
         return this.defineInRange(path, defaultSupplier.get(), min, max, clazz);
      }

      public <V extends Comparable<? super V>> ModConfigSpec.ConfigValue<V> defineInRange(List<String> path, V defaultValue, V min, V max, Class<V> clazz) {
         ModConfigSpec.Range<V> range = new ModConfigSpec.Range<>(clazz, min, max);
         return this.define(path, defaultValue, raw -> range.test(convertLike(raw, defaultValue)));
      }

      public <V extends Comparable<? super V>> ModConfigSpec.ConfigValue<V> defineInRange(
         List<String> path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz
      ) {
         return this.defineInRange(path, defaultSupplier.get(), min, max, clazz);
      }

      public <T> ModConfigSpec.ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator, Class<?> clazz) {
         return this.define(path, defaultSupplier.get(), validator);
      }

      public <T> ModConfigSpec.ConfigValue<T> define(List<String> path, ModConfigSpec.ValueSpec value, Supplier<T> defaultSupplier) {
         return this.define(path, defaultSupplier.get(), value::test);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         List<String> path,
         Supplier<List<? extends T>> defaultSupplier,
         Supplier<T> newElementSupplier,
         Predicate<Object> elementValidator,
         ModConfigSpec.Range<Integer> sizeRange
      ) {
         return this.define(
            path,
            defaultSupplier.get(),
            raw -> raw instanceof List<?> list && (sizeRange == null || sizeRange.test(list.size())) && list.stream().allMatch(elementValidator)
         );
      }

      public ModConfigSpec build() {
         return new ModConfigSpec(List.copyOf(this.values));
      }

      public <T> Pair<T, ModConfigSpec> configure(Function<ModConfigSpec.Builder, T> consumer) {
         T o = consumer.apply(this);
         return Pair.of(o, this.build());
      }

      private <V extends ModConfigSpec.ConfigValue<?>> V add(V value) {
         this.values.add(value);
         return value;
      }

      private List<String> fullPath(String path) {
         return this.fullPath(split(path));
      }

      private List<String> fullPath(List<String> path) {
         List<String> out = new ArrayList<>(this.currentPath);
         out.addAll(path);
         return List.copyOf(out);
      }

      private String comment() {
         String[] c = this.pendingComment;
         this.pendingComment = null;
         return c == null ? null : String.join("\n", c);
      }

      private static List<String> split(String path) {
         return Arrays.asList(path.split("\\."));
      }

      private static <T> T convertLike(Object raw, T def) {
         if (raw == null) {
            return null;
         } else if (def != null && !def.getClass().isInstance(raw)) {
            if (raw instanceof Number n) {
               if (def instanceof Integer) {
                  return (T)(Object)n.intValue();
               }

               if (def instanceof Long) {
                  return (T)(Object)n.longValue();
               }

               if (def instanceof Double) {
                  return (T)(Object)n.doubleValue();
               }

               if (def instanceof Float) {
                  return (T)(Object)n.floatValue();
               }
            }

            if (def instanceof Enum<?> e && raw instanceof String s) {
               return (T)ModConfigSpec.parseEnum((Class<? extends Enum>)e.getDeclaringClass(), s);
            } else {
               return (T)(def instanceof List && raw instanceof List ? raw : null);
            }
         } else {
            return (T)raw;
         }
      }
   }

   public static class ConfigValue<T> implements Supplier<T> {
      private final List<String> path;
      private final T defaultValue;
      private final String comment;
      private final Function<Object, T> converter;
      private T value;
      private ModConfigSpec owner;
      ModConfigSpec.Range<?> range;

      ConfigValue(List<String> path, T defaultValue, String comment, Function<Object, T> converter) {
         this.path = path;
         this.defaultValue = defaultValue;
         this.comment = comment;
         this.converter = converter;
      }

      public List<String> getPath() {
         return this.path;
      }

      @Override
      public T get() {
         return this.value != null ? this.value : this.defaultValue;
      }

      public T getRaw() {
         return this.get();
      }

      public T getDefault() {
         return this.defaultValue;
      }

      public void set(T value) {
         this.value = value;
      }

      public void save() {
         if (this.owner != null) {
            this.owner.save();
         }
      }

      public void clearCache() {
      }

      public ModConfigSpec.ValueSpec getSpec() {
         return new ModConfigSpec.ValueSpec(this);
      }

      public boolean neobridge$accepts(Object raw) {
         return raw != null && this.converter.apply(raw) != null;
      }

      public String neobridge$comment() {
         return this.comment;
      }

      public boolean neobridge$load(Object raw) {
         T converted = this.converter.apply(raw);
         if (converted == null) {
            return false;
         } else {
            this.value = converted;
            return true;
         }
      }
   }

   public static class DoubleValue extends ModConfigSpec.ConfigValue<Double> implements DoubleSupplier {
      DoubleValue(List<String> path, double def, double min, double max, String comment) {
         super(
            path,
            def,
            ModConfigSpec.rangeComment(comment, min, max),
            raw -> raw instanceof Number n && n.doubleValue() >= min && n.doubleValue() <= max ? n.doubleValue() : null
         );
         this.range = new ModConfigSpec.Range<>(Double.class, min, max);
      }

      @Override
      public double getAsDouble() {
         return this.get();
      }
   }

   public static class EnumValue<T extends Enum<T>> extends ModConfigSpec.ConfigValue<T> {
      EnumValue(List<String> path, T def, String comment, Predicate<Object> validator) {
         super(path, def, ModConfigSpec.enumComment(comment, def), raw -> {
            T parsed = (T)(raw instanceof String s ? ModConfigSpec.parseEnum(def.getDeclaringClass(), s) : null);
            return parsed == null || validator != null && !validator.test(parsed) ? null : parsed;
         });
      }
   }

   public static class IntValue extends ModConfigSpec.ConfigValue<Integer> implements IntSupplier {
      IntValue(List<String> path, int def, int min, int max, String comment) {
         super(
            path,
            def,
            ModConfigSpec.rangeComment(comment, min, max),
            raw -> raw instanceof Number n && n.longValue() >= min && n.longValue() <= max ? n.intValue() : null
         );
         this.range = new ModConfigSpec.Range<>(Integer.class, min, max);
      }

      @Override
      public int getAsInt() {
         return this.get();
      }
   }

   public static class LongValue extends ModConfigSpec.ConfigValue<Long> implements LongSupplier {
      LongValue(List<String> path, long def, long min, long max, String comment) {
         super(
            path,
            def,
            ModConfigSpec.rangeComment(comment, min, max),
            raw -> raw instanceof Number n && n.longValue() >= min && n.longValue() <= max ? n.longValue() : null
         );
         this.range = new ModConfigSpec.Range<>(Long.class, min, max);
      }

      @Override
      public long getAsLong() {
         return this.get();
      }
   }

   /** Descricao de um valor (comentario, intervalo, padrao), lida por ecras de configuracao. */
   public static class ValueSpec {
      private final ModConfigSpec.ConfigValue<?> value;

      ValueSpec(ModConfigSpec.ConfigValue<?> value) {
         this.value = value;
      }

      public String getComment() {
         return this.value.neobridge$comment();
      }

      public String getTranslationKey() {
         return null;
      }

      public boolean needsWorldRestart() {
         return false;
      }

      public Class<?> getClazz() {
         Object def = this.value.getDefault();
         return def == null ? Object.class : def.getClass();
      }

      @SuppressWarnings("unchecked")
      public <V extends Comparable<? super V>> ModConfigSpec.Range<V> getRange() {
         return (ModConfigSpec.Range<V>)this.value.range;
      }

      public Object getDefault() {
         return this.value.getDefault();
      }

      public boolean test(Object raw) {
         return this.value.neobridge$accepts(raw);
      }

      public Object correct(Object raw) {
         return this.test(raw) ? raw : this.getDefault();
      }
   }

   public static class Range<V extends Comparable<? super V>> implements Predicate<Object> {
      private final Class<? extends V> clazz;
      private final V min;
      private final V max;

      Range(Class<V> clazz, V min, V max) {
         this.clazz = clazz;
         this.min = min;
         this.max = max;
      }

      public Class<? extends V> getClazz() {
         return this.clazz;
      }

      public V getMin() {
         return this.min;
      }

      public V getMax() {
         return this.max;
      }

      @Override
      public boolean test(Object t) {
         if (!this.clazz.isInstance(t)) {
            return false;
         }

         V c = this.clazz.cast(t);
         return c.compareTo(this.min) >= 0 && c.compareTo(this.max) <= 0;
      }

      public Object correct(Object value, Object def) {
         return this.test(value) ? value : def;
      }

      @Override
      public String toString() {
         return this.min + " ~ " + this.max;
      }
   }
}
