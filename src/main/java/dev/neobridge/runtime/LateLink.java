package dev.neobridge.runtime;

import com.google.common.collect.MapMaker;
import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.loader.RuntimeNames;
import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * Resolucao em tempo real. O JarPatcher troca cada chamada/campo de API que nao existe por um invokedynamic com
 * este bootstrap. Na primeira execucao procura-se o membro no ambiente real (pode vir da Fabric API, de outro mod
 * ou de um mixin); se nao existir, a chamada passa a devolver um valor seguro e fica um aviso no log, em vez do
 * NoSuchMethodError/NoSuchFieldError que derrubava o mod.
 */
public final class LateLink {
   public static final int STATIC = 0;
   public static final int VIRTUAL = 1;
   public static final int INTERFACE = 2;
   public static final int GET_FIELD = 3;
   public static final int PUT_FIELD = 4;
   public static final int GET_STATIC = 5;
   public static final int PUT_STATIC = 6;
   /** super.metodo(): nunca pode ser entregue ao objeto, senao chamava-se a si proprio */
   public static final int SUPER = 7;
   private static final int MAX_WARNINGS = 200;
   private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
   private static final AtomicInteger REAL = new AtomicInteger();
   private static final AtomicInteger SAFE = new AtomicInteger();
   /** Membros que nao existem e passaram ao valor seguro, com quem os pediu (para o /neobridge tempo-real). */
   private static final Map<String, LateLink.Fallback> FALLBACKS = new ConcurrentHashMap<>();
   private static final AtomicBoolean SILENCED = new AtomicBoolean();
   private static final ConcurrentMap<Object, Map<String, Object>> FIELDS = new MapMaker().weakKeys().makeMap();
   private static final Map<String, Object> STATIC_FIELDS = new ConcurrentHashMap<>();
   private static final Object NULL = new Object();
   private static final MethodHandle NONE = MethodHandles.constant(Object.class, null);
   private static final MethodHandle DISPATCH;
   private static final MethodHandle VGET;
   private static final MethodHandle VSET;
   private static final MethodHandle SGET;
   private static final MethodHandle SSET;

   static {
      try {
         DISPATCH = LOOKUP.findVirtual(Site.class, "invoke", MethodType.methodType(Object.class, Object[].class));
         VGET = LOOKUP.findStatic(LateLink.class, "virtualGet", MethodType.methodType(Object.class, String.class, Class.class, Object.class));
         VSET = LOOKUP.findStatic(LateLink.class, "virtualSet", MethodType.methodType(void.class, String.class, Object.class, Object.class));
         SGET = LOOKUP.findStatic(LateLink.class, "staticGet", MethodType.methodType(Object.class, String.class, Class.class));
         SSET = LOOKUP.findStatic(LateLink.class, "staticSet", MethodType.methodType(void.class, String.class, Object.class));
      } catch (ReflectiveOperationException e) {
         throw new ExceptionInInitializerError(e);
      }
   }

   private LateLink() {
   }

   /** Bootstrap dos invokedynamic gerados pelo JarPatcher. */
   public static CallSite bootstrap(MethodHandles.Lookup caller, String name, MethodType type, int kind, Class<?> owner) {
      MethodHandle target = null;
      try {
         target = switch (kind) {
            case STATIC, VIRTUAL, INTERFACE -> findMethod(owner, name, kind == STATIC ? type : type.dropParameterTypes(0, 1), kind == STATIC);
            case SUPER -> findSuper(caller, owner, name, type.dropParameterTypes(0, 1));
            default -> findField(owner, name, kind == GET_FIELD || kind == GET_STATIC ? type.returnType() : type.parameterType(type.parameterCount() - 1), kind);
         };
         if (target != null) {
            target = target.asType(type);
         }
      } catch (RuntimeException | LinkageError e) {
         target = null;
      }

      if (target != null) {
         REAL.incrementAndGet();
         return new ConstantCallSite(target);
      }

      SAFE.incrementAndGet();
      return new ConstantCallSite(fallback(owner, name, type, kind, caller.lookupClass()));
   }

   // ---- procura no ambiente real ----

   private static List<String> names(Class<?> owner, String name, Class<?>[] params) {
      // membros que o NeoForge so mudou de assinatura existem com outro nome em producao (intermediary)
      if (!owner.getName().startsWith("net.minecraft.")) {
         return List.of(name);
      }

      Set<String> out = new java.util.LinkedHashSet<>();
      out.add(name);
      try {
         if (params == null) {
            out.add(RuntimeNames.field(owner, name));
         } else {
            // tambem com menos parametros: a versao vanilla de um metodo a que o NeoForge acrescentou argumentos
            for (int k = params.length; k >= 0; k--) {
               out.add(RuntimeNames.method(owner, name, java.util.Arrays.copyOf(params, k)));
            }
         }
      } catch (RuntimeException | LinkageError ignored) {
      }

      return List.copyOf(out);
   }

   private static List<Class<?>> hierarchy(Class<?> start) {
      List<Class<?>> out = new java.util.ArrayList<>();
      Set<Class<?>> seen = new HashSet<>();
      ArrayDeque<Class<?>> queue = new ArrayDeque<>();
      queue.add(start);
      while (!queue.isEmpty()) {
         Class<?> c = queue.poll();
         if (c == null || !seen.add(c)) {
            continue;
         }

         out.add(c);
         if (c.getSuperclass() != null) {
            queue.add(c.getSuperclass());
         }

         queue.addAll(List.of(c.getInterfaces()));
      }

      return out;
   }

   /** Mesmo nome, mesmo tipo (estatico ou nao), parametros iguais ou um prefixo (versoes NeoForge com argumentos a mais). */
   static MethodHandle findMethod(Class<?> owner, String name, MethodType mt, boolean isStatic) {
      Class<?>[] params = mt.parameterArray();
      Method prefix = null;
      for (String n : names(owner, name, params)) {
         for (Class<?> c : hierarchy(owner)) {
            Method[] declared;
            try {
               declared = c.getDeclaredMethods();
            } catch (LinkageError e) {
               continue;
            }

            for (Method m : declared) {
               // privados ficam de fora: um metodo NeoForge publico nunca e um privado vanilla com o mesmo nome
               if (!m.getName().equals(n) || Modifier.isStatic(m.getModifiers()) != isStatic || Modifier.isPrivate(m.getModifiers())) {
                  continue;
               }

               Class<?>[] p = m.getParameterTypes();
               if (p.length > params.length || !returnFits(m.getReturnType(), mt.returnType())) {
                  continue;
               }

               boolean matches = true;
               for (int i = 0; i < p.length && matches; i++) {
                  matches = p[i].isAssignableFrom(params[i]) || p[i] == params[i];
               }

               if (!matches) {
                  continue;
               }

               if (p.length == params.length) {
                  MethodHandle mh = unreflect(m);
                  if (mh != null) {
                     return mh;
                  }
               } else if (prefix == null) {
                  prefix = m;
               }
            }
         }
      }

      if (prefix != null) {
         MethodHandle mh = unreflect(prefix);
         if (mh != null) {
            int from = (isStatic ? 0 : 1) + prefix.getParameterCount();
            return MethodHandles.dropArguments(mh, from, List.of(params).subList(prefix.getParameterCount(), params.length));
         }
      }

      return null;
   }

   private static MethodHandle findSuper(MethodHandles.Lookup caller, Class<?> owner, String name, MethodType mt) {
      for (String n : names(owner, name, mt.parameterArray())) {
         try {
            return caller.findSpecial(owner, n, mt, caller.lookupClass());
         } catch (ReflectiveOperationException ignored) {
         }
      }

      return null;
   }

   private static boolean returnFits(Class<?> actual, Class<?> wanted) {
      if (wanted == void.class) {
         return true;
      }

      if (actual == void.class) {
         return false;
      }

      if (wanted.isPrimitive() || actual.isPrimitive()) {
         return wanted == actual;
      }

      // referencias: o asType insere o cast quando o tipo declarado e mais geral
      return wanted.isAssignableFrom(actual) || actual.isAssignableFrom(wanted);
   }

   private static MethodHandle unreflect(Method m) {
      try {
         m.setAccessible(true);
         return LOOKUP.unreflect(m);
      } catch (RuntimeException | IllegalAccessException e) {
         return null;
      }
   }

   private static MethodHandle findField(Class<?> owner, String name, Class<?> type, int kind) {
      boolean isStatic = kind == GET_STATIC || kind == PUT_STATIC;
      boolean get = kind == GET_FIELD || kind == GET_STATIC;
      for (String n : names(owner, name, null)) {
         for (Class<?> c : hierarchy(owner)) {
            try {
               Field f = c.getDeclaredField(n);
               if (Modifier.isStatic(f.getModifiers()) != isStatic || !type.isAssignableFrom(f.getType()) && !f.getType().isAssignableFrom(type)) {
                  continue;
               }

               if (!get && Modifier.isFinal(f.getModifiers())) {
                  return null;
               }

               f.setAccessible(true);
               return get ? LOOKUP.unreflectGetter(f) : LOOKUP.unreflectSetter(f);
            } catch (NoSuchFieldException | IllegalAccessException | RuntimeException | LinkageError ignored) {
            }
         }
      }

      return null;
   }

   // ---- quando o membro nao existe ----

   private static MethodHandle fallback(Class<?> owner, String name, MethodType type, int kind, Class<?> caller) {
      String member = owner.getName() + "." + name;
      switch (kind) {
         case VIRTUAL, INTERFACE -> {
            // o metodo pode existir so em alguns objetos (subclasses de outros mods): decide-se por classe do recetor
            Site site = new Site(owner, name, type, caller);
            return DISPATCH.bindTo(site).asCollector(Object[].class, type.parameterCount()).asType(type);
         }
         case STATIC, SUPER -> {
            Object value = defaultValue(type.returnType(), null, null);
            warn(member, "metodo inexistente; devolve " + describe(value, type.returnType()), caller);
            return constant(type, value);
         }
         case GET_FIELD, PUT_FIELD -> {
            warn(member, "campo inexistente; o NeoBridge guarda o valor em cada objeto", caller);
            return kind == GET_FIELD
               ? MethodHandles.insertArguments(VGET, 0, name, type.returnType()).asType(type)
               : MethodHandles.insertArguments(VSET, 0, name).asType(type);
         }
         default -> {
            warn(member, "campo estatico inexistente; o NeoBridge guarda o valor", caller);
            // valor inicial com sentido (ex.: TagKey de Tags.Items -> tag vazia em vez de null)
            if (kind == GET_STATIC) {
               Object initial = staticDefault(owner.getName(), name, type.returnType());
               if (initial != null) {
                  STATIC_FIELDS.putIfAbsent(member, initial);
               }
            }

            return kind == GET_STATIC
               ? MethodHandles.insertArguments(SGET, 0, member, type.returnType()).asType(type)
               : MethodHandles.insertArguments(SSET, 0, member).asType(type);
         }
      }
   }

   private static MethodHandle constant(MethodType type, Object value) {
      Class<?> rt = type.returnType();
      if (rt == void.class || rt.isPrimitive() || value == null) {
         return MethodHandles.empty(type);
      }

      return MethodHandles.dropArguments(MethodHandles.constant(rt, value), 0, type.parameterList());
   }

   static final class Site {
      private final Class<?> owner;
      private final String name;
      private final MethodType type;
      private final MethodType withoutReceiver;
      private final Class<?> caller;
      private final ClassValue<MethodHandle> perClass = new ClassValue<>() {
         @Override
         protected MethodHandle computeValue(Class<?> receiver) {
            try {
               MethodHandle mh = findMethod(receiver, Site.this.name, Site.this.withoutReceiver, false);
               return mh != null ? mh : NONE;
            } catch (RuntimeException | LinkageError e) {
               return NONE;
            }
         }
      };

      Site(Class<?> owner, String name, MethodType type, Class<?> caller) {
         this.owner = owner;
         this.name = name;
         this.type = type;
         this.withoutReceiver = type.dropParameterTypes(0, 1);
         this.caller = caller;
      }

      Object invoke(Object[] args) throws Throwable {
         Object self = args[0];
         if (self == null) {
            throw new NullPointerException("NeoBridge: " + this.owner.getName() + "." + this.name + " chamado em null");
         }

         MethodHandle mh = this.perClass.get(self.getClass());
         if (mh != NONE) {
            return mh.invokeWithArguments(args);
         }

         Object value = defaultValue(this.type.returnType(), self, this.owner);
         warn(this.owner.getName() + "." + this.name, "metodo inexistente; devolve " + describe(value, this.type.returnType()), this.caller);
         return value;
      }
   }

   // ---- campos que o NeoForge adiciona: guardados por objeto ----

   static Object virtualGet(String name, Class<?> type, Object self) {
      Map<String, Object> fields = FIELDS.get(self);
      Object value = fields == null ? null : fields.get(name);
      if (value == null) {
         return defaultValue(type, null, null);
      }

      return value == NULL ? null : value;
   }

   static void virtualSet(String name, Object self, Object value) {
      FIELDS.computeIfAbsent(self, k -> new ConcurrentHashMap<>()).put(name, value == null ? NULL : value);
   }

   static Object staticGet(String key, Class<?> type) {
      Object value = STATIC_FIELDS.get(key);
      if (value == null) {
         return defaultValue(type, null, null);
      }

      return value == NULL ? null : value;
   }

   static void staticSet(String key, Object value) {
      STATIC_FIELDS.put(key, value == null ? NULL : value);
   }

   // ---- valores seguros ----

   /**
    * Valor devolvido quando a API nao existe: zero/false, colecoes e Optional vazios, ItemStack.EMPTY... e, para
    * metodos de "builder" (devolvem o tipo do proprio objeto), o proprio objeto, para a cadeia continuar.
    */
   public static Object defaultValue(Class<?> t, Object self, Class<?> owner) {
      if (t == void.class) {
         return null;
      }

      if (t.isPrimitive()) {
         return zero(t);
      }

      if (self != null && owner != null && t != Object.class && t.isAssignableFrom(owner) && t.isInstance(self)) {
         return self;
      }

      if (t == Optional.class) {
         return Optional.empty();
      } else if (t == OptionalInt.class) {
         return OptionalInt.empty();
      } else if (t == OptionalLong.class) {
         return OptionalLong.empty();
      } else if (t == OptionalDouble.class) {
         return OptionalDouble.empty();
      } else if (t == Set.class) {
         return Set.of();
      } else if (t == Map.class) {
         return Map.of();
      } else if (t == List.class || t == Collection.class || t == Iterable.class) {
         return List.of();
      } else if (t == Stream.class) {
         return Stream.empty();
      } else if (t == IntStream.class) {
         return IntStream.empty();
      } else if (t == LongStream.class) {
         return LongStream.empty();
      } else if (t == DoubleStream.class) {
         return DoubleStream.empty();
      } else if (t.isArray()) {
         return Array.newInstance(t.getComponentType(), 0);
      } else if (t == String.class) {
         return "";
      } else if (t == Boolean.class) {
         return Boolean.FALSE;
      } else if (t == Integer.class || t == Long.class || t == Short.class || t == Byte.class || t == Float.class || t == Double.class || t == Character.class) {
         return zero(primitiveOf(t));
      }

      return minecraftDefault(t);
   }

   private static Object minecraftDefault(Class<?> t) {
      // so olhar para o nome: comparar com ItemStack.class carregava o jogo quando quem pede e um plugin de mixin de um mod, e as
      // classes carregadas antes de os mixins estarem prontos ficam sem eles
      if (!t.getName().startsWith("net.minecraft.") && !t.getSimpleName().equals("FluidStack") && !t.getSimpleName().equals("TriState")) {
         return null;
      }

      try {
         if (t == net.minecraft.world.item.ItemStack.class) {
            return net.minecraft.world.item.ItemStack.EMPTY;
         } else if (t == net.neoforged.neoforge.fluids.FluidStack.class) {
            return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
         } else if (t == net.minecraft.world.InteractionResult.class) {
            return net.minecraft.world.InteractionResult.PASS;
         } else if (t == net.minecraft.world.ItemInteractionResult.class) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
         } else if (t == net.minecraft.network.chat.Component.class) {
            return net.minecraft.network.chat.Component.empty();
         } else if (t == net.minecraft.nbt.CompoundTag.class) {
            return new net.minecraft.nbt.CompoundTag();
         } else if (t == net.neoforged.neoforge.common.util.TriState.class) {
            return net.neoforged.neoforge.common.util.TriState.DEFAULT;
         }
      } catch (LinkageError ignored) {
      }

      return null;
   }

   private static Class<?> primitiveOf(Class<?> box) {
      return MethodType.methodType(box).unwrap().returnType();
   }

   private static Object zero(Class<?> t) {
      if (t == boolean.class) {
         return Boolean.FALSE;
      } else if (t == char.class) {
         return (char)0;
      } else if (t == byte.class) {
         return (byte)0;
      } else if (t == short.class) {
         return (short)0;
      } else if (t == int.class) {
         return 0;
      } else if (t == long.class) {
         return 0L;
      } else if (t == float.class) {
         return 0.0F;
      } else {
         return 0.0;
      }
   }

   private static String describe(Object value, Class<?> type) {
      if (type == void.class) {
         return "nada (chamada ignorada)";
      }

      if (value == null) {
         return "null";
      }

      String s = String.valueOf(value);
      return s.length() > 40 ? type.getSimpleName() : s;
   }

   // ---- usados pelas classes vazias geradas para APIs NeoForge sem emulacao (EventStubs) ----

   public static void stubCalled(String owner, String member) {
      String key = owner.replace('/', '.') + "." + member;
      if (!FALLBACKS.containsKey(key)) {
         // a classe vazia nao pertence a nenhum mod: quem pediu e o primeiro frame que vem de um mod NeoForge
         Class<?> caller = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
            .walk(frames -> frames.map(StackWalker.StackFrame::getDeclaringClass).filter(c -> NeoModManager.modIdOf(c) != null).findFirst().orElse(null));
         warn(key, "classe NeoForge ainda nao emulada; devolve um valor seguro", caller);
      }
   }

   /**
    * Chamado pelos metodos por encher das classes escritas a partir das assinaturas do NeoForge. Antes devolviam
    * null em silencio, o que rebentava no mod longe da causa e passava ao lado desta rede, que so apanha erros de
    * ligacao. Agora registam-se como os outros, e o /neobridge tempo-real diz que metodos e que mod ficaram sem
    * resposta -- que e a lista por onde se comeca a encher os corpos a serio.
    */
   public static Object stub(Class<?> type, Object self, Class<?> owner, String ownerName, String member) {
      stubCalled(ownerName, member);
      return defaultValue(type, self, owner);
   }

   /** Valor inicial de um campo estatico de uma classe vazia (ex.: TagKey de Tags.Items -&gt; tag vazia). */
   public static Object staticDefault(String owner, String name, Class<?> type) {
      try {
         if (type == net.minecraft.tags.TagKey.class) {
            net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>> registry = tagRegistry(owner);
            if (registry != null) {
               return net.minecraft.tags.TagKey.create(
                  (net.minecraft.resources.ResourceKey)registry,
                  net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("neobridge", "missing/" + name.toLowerCase(Locale.ROOT))
               );
            }
         }
      } catch (RuntimeException | LinkageError ignored) {
      }

      return defaultValue(type, null, null);
   }

   private static net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>> tagRegistry(String owner) {
      String simple = owner.substring(Math.max(owner.lastIndexOf('/'), owner.lastIndexOf('.')) + 1);
      simple = simple.substring(simple.lastIndexOf('$') + 1);
      return switch (simple) {
         case "Items" -> net.minecraft.core.registries.Registries.ITEM;
         case "Blocks" -> net.minecraft.core.registries.Registries.BLOCK;
         case "Fluids" -> net.minecraft.core.registries.Registries.FLUID;
         case "EntityTypes", "Entities" -> net.minecraft.core.registries.Registries.ENTITY_TYPE;
         case "Biomes" -> net.minecraft.core.registries.Registries.BIOME;
         case "Enchantments" -> net.minecraft.core.registries.Registries.ENCHANTMENT;
         case "DamageTypes" -> net.minecraft.core.registries.Registries.DAMAGE_TYPE;
         case "Structures" -> net.minecraft.core.registries.Registries.STRUCTURE;
         default -> null;
      };
   }

   // ---- log ----

   private static void warn(String member, String detail, Class<?> caller) {
      if (FALLBACKS.containsKey(member)) {
         return;
      }

      if (FALLBACKS.size() >= MAX_WARNINGS) {
         if (SILENCED.compareAndSet(false, true)) {
            NeoBridge.LOG.warn("Tempo real: demasiados avisos; os seguintes ficam em silencio");
         }
      } else {
         // nomes Mojang (Item$Properties) em vez dos intermediarios (class_1792$class_1793) que se veem em producao
         LateLink.Fallback fallback = new LateLink.Fallback(RuntimeNames.readable(member), RuntimeNames.readable(detail), caller);
         if (FALLBACKS.putIfAbsent(member, fallback) == null) {
            String mod = NeoModManager.modIdOf(caller);
            NeoBridge.LOG.warn("Tempo real: {} nao existe neste ambiente{}; {}", fallback.member(), mod == null ? "" : " (pedido por " + mod + ")", fallback.detail());
         }
      }
   }

   /** Quantas ligacoes encontraram o membro real e quantas usam o valor seguro. */
   public static int[] stats() {
      return new int[]{REAL.get(), SAFE.get()};
   }

   /** Membro em falta que ja foi usado: o que o NeoBridge fez e a classe que o pediu. */
   public record Fallback(String member, String detail, Class<?> caller) {
   }

   public static List<LateLink.Fallback> fallbacks() {
      return FALLBACKS.values().stream().sorted(java.util.Comparator.comparing(LateLink.Fallback::member)).toList();
   }

   /** Se houve tantos membros em falta que os ultimos deixaram de ser registados. */
   public static boolean silenced() {
      return SILENCED.get();
   }
}
