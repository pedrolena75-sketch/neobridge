package net.neoforged.neoforge.common;

import com.electronwill.nightconfig.core.InMemoryFormat;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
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

   private final Map<List<String>, String> levelComments;
   private final Map<List<String>, String> levelTranslations;

   private ModConfigSpec(List<ModConfigSpec.ConfigValue<?>> values, Map<List<String>, String> levelComments, Map<List<String>, String> levelTranslations) {
      this.values = values;
      this.levelComments = levelComments;
      this.levelTranslations = levelTranslations;
      values.forEach(v -> v.owner = this);
   }

   public List<ModConfigSpec.ConfigValue<?>> neobridge$values() {
      return Collections.unmodifiableList(this.values);
   }

   public String getLevelComment(List<String> path) {
      return this.levelComments.get(path);
   }

   public String getLevelTranslationKey(List<String> path) {
      return this.levelTranslations.get(path);
   }

   /** Os valores que so mudam ao reabrir o mundo (ou o jogo) passam a valer. */
   public void resetCaches(ModConfigSpec.RestartType type) {
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         if (v.restart == type) {
            v.clearCache();
         }
      }
   }

   public void afterReload() {
      this.resetCaches(ModConfigSpec.RestartType.NONE);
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
      Config spec = tree();
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         spec.set(v.getPath(), v.getSpec());
      }

      return spec;
   }

   /** Arvore caminho -&gt; ConfigValue. */
   public UnmodifiableConfig getValues() {
      Config values = tree();
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         values.set(v.getPath(), v);
      }

      return values;
   }

   /** Pela ordem em que o mod os definiu, que e a que se ve no ecra. */
   private static Config tree() {
      return Config.of(LinkedHashMap::new, InMemoryFormat.withUniversalSupport());
   }

   /**
    * Os valores de agora (ModConfig.getConfigData do Forge).
    * shortcut: e uma copia, o que o mod la escrever nao vai para o ficheiro; ligar ao ConfigIO se um mod precisar.
    */
   public CommentedConfig neobridge$snapshot() {
      CommentedConfig copy = CommentedConfig.copy(tree());
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         Object now = v.get();
         copy.set(v.getPath(), now instanceof Enum<?> e ? e.name() : now);
      }

      return copy;
   }

   /** Como {@link #correct}, devolvendo quantos valores foram repostos. */
   public int neobridge$correct(CommentedConfig config) {
      int fixed = 0;
      for (ModConfigSpec.ConfigValue<?> v : this.values) {
         Object raw = config.get(v.getPath());
         if (raw == null || !v.neobridge$load(raw)) {
            Object fallback = v.getDefault() instanceof Enum<?> e ? e.name() : v.getDefault();
            Object right = raw == null || v.range == null ? fallback : v.range.correct(raw, fallback);
            config.set(v.getPath(), right);
            v.neobridge$load(right); // senao, ao reler, ficava o valor de antes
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

   public boolean isCorrect(com.electronwill.nightconfig.core.UnmodifiableCommentedConfig config) {
      return this.values.stream().allMatch(v -> v.neobridge$accepts(config.get(v.getPath())));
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
      private final Map<List<String>, String> levelComments = new HashMap<>();
      private final Map<List<String>, String> levelTranslations = new HashMap<>();
      private String[] pendingComment;
      private String pendingTranslation;
      private ModConfigSpec.RestartType pendingRestart = ModConfigSpec.RestartType.NONE;

      public ModConfigSpec.Builder comment(String comment) {
         this.pendingComment = new String[]{comment};
         return this;
      }

      public ModConfigSpec.Builder comment(String... comment) {
         this.pendingComment = comment;
         return this;
      }

      public ModConfigSpec.Builder translation(String translationKey) {
         this.pendingTranslation = translationKey;
         return this;
      }

      public ModConfigSpec.Builder worldRestart() {
         this.pendingRestart = ModConfigSpec.RestartType.WORLD;
         return this;
      }

      public ModConfigSpec.Builder gameRestart() {
         this.pendingRestart = ModConfigSpec.RestartType.GAME;
         return this;
      }

      public ModConfigSpec.Builder push(String path) {
         return this.push(split(path));
      }

      public ModConfigSpec.Builder push(List<String> path) {
         this.currentPath.addAll(path);
         List<String> level = List.copyOf(this.currentPath);
         String comment = this.comment();
         if (comment != null) {
            this.levelComments.put(level, comment);
         }

         if (this.pendingTranslation != null) {
            this.levelTranslations.put(level, this.pendingTranslation);
            this.pendingTranslation = null;
         }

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

      public ModConfigSpec.FloatValue defineInRange(String path, float defaultValue, float min, float max) {
         return this.add(new ModConfigSpec.FloatValue(this.fullPath(path), defaultValue, min, max, this.comment()));
      }

      public ModConfigSpec.FloatValue defineInRange(List<String> path, float defaultValue, float min, float max) {
         return this.add(new ModConfigSpec.FloatValue(this.fullPath(path), defaultValue, min, max, this.comment()));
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
         return this.list(this.fullPath(path), defaultSupplier.get(), null, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         String path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultSupplier.get(), newElementSupplier, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultSupplier.get(), null, elementValidator, null);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultSupplier.get(), newElementSupplier, elementValidator, null);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
         return this.list(this.fullPath(path), defaultValue, null, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultValue, newElementSupplier, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultValue, newElementSupplier, elementValidator, null);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         String path, List<? extends T> defaultValue, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultValue, null, elementValidator, null);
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
         return this.list(this.fullPath(path), defaultSupplier.get(), null, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         List<String> path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultSupplier.get(), newElementSupplier, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultSupplier.get(), null, elementValidator, null);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultSupplier.get(), newElementSupplier, elementValidator, null);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
         return this.list(this.fullPath(path), defaultValue, null, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineList(
         List<String> path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultValue, newElementSupplier, elementValidator, NOT_EMPTY);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultValue, newElementSupplier, elementValidator, null);
      }

      public <T> ModConfigSpec.ConfigValue<List<? extends T>> defineListAllowEmpty(
         List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator
      ) {
         return this.list(this.fullPath(path), defaultValue, null, elementValidator, null);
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
         ModConfigSpec.ConfigValue<V> value = this.define(path, defaultValue, raw -> range.test(convertLike(raw, defaultValue)));
         value.range = range;
         return value;
      }

      public <V extends Comparable<? super V>> ModConfigSpec.ConfigValue<V> defineInRange(
         String path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz
      ) {
         return this.defineInRange(path, defaultSupplier.get(), min, max, clazz);
      }

      public <V extends Comparable<? super V>> ModConfigSpec.ConfigValue<V> defineInRange(List<String> path, V defaultValue, V min, V max, Class<V> clazz) {
         ModConfigSpec.Range<V> range = new ModConfigSpec.Range<>(clazz, min, max);
         ModConfigSpec.ConfigValue<V> value = this.define(path, defaultValue, raw -> range.test(convertLike(raw, defaultValue)));
         value.range = range;
         return value;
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
         return this.list(this.fullPath(path), defaultSupplier.get(), newElementSupplier, elementValidator, sizeRange);
      }

      public ModConfigSpec build() {
         return new ModConfigSpec(List.copyOf(this.values), Map.copyOf(this.levelComments), Map.copyOf(this.levelTranslations));
      }

      public <T> Pair<T, ModConfigSpec> configure(Function<ModConfigSpec.Builder, T> consumer) {
         T o = consumer.apply(this);
         return Pair.of(o, this.build());
      }

      private static final ModConfigSpec.Range<Integer> NOT_EMPTY = ModConfigSpec.Range.of(1, Integer.MAX_VALUE);

      private <T> ModConfigSpec.ConfigValue<List<? extends T>> list(
         List<String> path, List<? extends T> defaultValue, Supplier<T> newElement, Predicate<Object> elementValidator, ModConfigSpec.Range<Integer> size
      ) {
         ModConfigSpec.ConfigValue<List<? extends T>> value = new ModConfigSpec.ConfigValue<>(path, defaultValue, this.comment(), raw -> {
            // uma lista vazia no ficheiro aceita-se sempre, para nao repor o que alguem apagou de proposito
            boolean valid = raw instanceof List<?> list && (size == null || size == NOT_EMPTY || size.test(list.size())) && list.stream().allMatch(elementValidator);
            return valid ? List.copyOf((Collection<? extends T>)raw) : null;
         });
         value.element = elementValidator;
         value.newElement = newElement;
         value.size = size;
         return this.add(value);
      }

      private <V extends ModConfigSpec.ConfigValue<?>> V add(V value) {
         value.builder = this;
         value.translation = this.pendingTranslation;
         value.restart = this.pendingRestart;
         this.pendingTranslation = null;
         this.pendingRestart = ModConfigSpec.RestartType.NONE;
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
      /** O que esta no ficheiro: igual ao value, menos nos que esperam por reabrir o mundo ou o jogo. */
      private T raw;
      private ModConfigSpec owner;
      ModConfigSpec.Builder builder;
      String translation;
      ModConfigSpec.RestartType restart = ModConfigSpec.RestartType.NONE;
      private Predicate<Object> element;
      private Supplier<?> newElement;
      private ModConfigSpec.Range<Integer> size;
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
         return this.raw != null ? this.raw : this.defaultValue;
      }

      public T getRaw(Config config, List<String> path, Supplier<T> defaultSupplier) {
         return config.getOrElse(path, defaultSupplier);
      }

      public ModConfigSpec.Builder next() {
         return this.builder;
      }

      public T getDefault() {
         return this.defaultValue;
      }

      public void set(T value) {
         this.raw = value;
         if (this.restart == ModConfigSpec.RestartType.NONE) {
            this.value = value;
         }
      }

      public void save() {
         if (this.owner != null) {
            this.owner.save();
         }
      }

      public void clearCache() {
         this.value = this.raw;
      }

      public ModConfigSpec.ValueSpec getSpec() {
         return this.element == null ? new ModConfigSpec.ValueSpec(this) : new ModConfigSpec.ListValueSpec(this);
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
            // a primeira leitura vale logo
            boolean first = this.raw == null;
            this.set(converted);
            if (first) {
               this.value = converted;
            }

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

   /** Do Forge: o mesmo com menos casas. */
   public static class FloatValue extends ModConfigSpec.ConfigValue<Float> implements Supplier<Float> {
      FloatValue(List<String> path, float def, float min, float max, String comment) {
         super(
            path,
            def,
            ModConfigSpec.rangeComment(comment, min, max),
            raw -> raw instanceof Number n && n.floatValue() >= min && n.floatValue() <= max ? n.floatValue() : null
         );
         this.range = new ModConfigSpec.Range<>(Float.class, min, max);
      }
   }

   public static class EnumValue<T extends Enum<T>> extends ModConfigSpec.ConfigValue<T> {
      EnumValue(List<String> path, T def, String comment, Predicate<Object> validator) {
         super(path, def, ModConfigSpec.enumComment(comment, def), raw -> {
            T parsed = (T)(raw instanceof String s ? ModConfigSpec.parseEnum(def.getDeclaringClass(), s) : def.getDeclaringClass().isInstance(raw) ? raw : null);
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
         return this.value.translation;
      }

      public ModConfigSpec.RestartType restartType() {
         return this.value.restart;
      }

      public boolean needsWorldRestart() {
         return this.value.restart == ModConfigSpec.RestartType.WORLD;
      }

      public Class<?> getClazz() {
         Object def = this.value.getDefault();
         return def == null ? Object.class : def instanceof Enum<?> e ? e.getDeclaringClass() : def.getClass();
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
         // fora do limite fica no limite mais perto, como no NeoForge; o que nem e do tipo certo volta ao de origem
         return this.test(raw) ? raw : this.value.range == null ? this.getDefault() : this.value.range.correct(raw, this.getDefault());
      }
   }

   public static class ListValueSpec extends ModConfigSpec.ValueSpec {
      private final ModConfigSpec.ConfigValue<?> list;

      ListValueSpec(ModConfigSpec.ConfigValue<?> value) {
         super(value);
         this.list = value;
      }

      /** null se o mod nao disse como se faz um elemento novo. */
      public Supplier<?> getNewElementSupplier() {
         return this.list.newElement;
      }

      public boolean testElement(Object value) {
         return this.list.element.test(value);
      }

      public ModConfigSpec.Range<Integer> getSizeRange() {
         return this.list.size;
      }

      @Override
      public boolean test(Object raw) {
         return super.test(raw) && (this.list.size == null || this.list.size.test(((List<?>)raw).size()));
      }
   }

   /** Quando e que um valor mudado passa a valer. */
   public enum RestartType {
      NONE,
      WORLD,
      GAME;

      public ModConfigSpec.RestartType with(ModConfigSpec.RestartType other) {
         return other.compareTo(this) > 0 ? other : this;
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

      public static ModConfigSpec.Range<Integer> of(int min, int max) {
         return new ModConfigSpec.Range<>(Integer.class, min, max);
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
         if (value instanceof Number n && this.min instanceof Number low && this.max instanceof Number high) {
            return n.doubleValue() < low.doubleValue() ? this.min : n.doubleValue() > high.doubleValue() ? this.max : value;
         }

         if (!this.clazz.isInstance(value)) {
            return def;
         }

         V c = this.clazz.cast(value);
         return c.compareTo(this.min) < 0 ? this.min : c.compareTo(this.max) > 0 ? this.max : value;
      }

      @Override
      public String toString() {
         return this.min + " ~ " + this.max;
      }
   }
}
