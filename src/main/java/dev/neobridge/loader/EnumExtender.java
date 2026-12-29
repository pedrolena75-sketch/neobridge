package dev.neobridge.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.mappingio.tree.MappingTree;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * As constantes que os mods juntam aos enums do jogo (enumExtensions no neoforge.mods.toml), como o RuntimeEnumExtender
 * do FML. O ExtensionBridgePlugin poe uma chamada a {@link #extend} mesmo antes de o enum guardar o $VALUES.
 *
 * <p>Tres enums tem no NeoForge um construtor so para os mods, com um argumento que o vanilla nao conhece (a pose do
 * ArmPose, o recurso do ItemDisplayContext, o estilo do Rarity): esse argumento fica ca, em {@link #extra}.
 */
public final class EnumExtender {
   private static final Map<String, List<Entry>> ENTRIES = new ConcurrentHashMap<>();
   private static final Map<Object, Object> EXTRA = Collections.synchronizedMap(new IdentityHashMap<>());
   /** Os que no NeoForge recebem o ordinal como primeiro argumento (IndexedEnum). */
   private static final Set<String> INDEXED = Set.of(
      "net/minecraft/world/item/ItemDisplayContext", "net/minecraft/world/item/ItemUseAnimation", "net/minecraft/world/item/Rarity"
   );

   private EnumExtender() {
   }

   private record Entry(String mod, String name, String desc, boolean indexed, JsonElement params) {
   }

   /** Le os ficheiros enumExtensions do jar. Tem de correr antes de os enums do jogo carregarem. */
   static void read(ZipFile jar, List<Map<String, Object>> mods, java.util.function.Supplier<MappingTree> mappings, String runtimeNs) throws IOException {
      for (Map<String, Object> mod : mods) {
         ZipEntry file = mod.get("enumExtensions") == null ? null : jar.getEntry(mod.get("enumExtensions").toString());
         if (file == null) {
            continue;
         }

         MappingTree tree = mappings.get();
         try (InputStream in = jar.getInputStream(file)) {
            for (JsonElement e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("entries")) {
               JsonObject o = e.getAsJsonObject();
               String owner = o.get("enum").getAsString();
               String runtimeOwner = Type.getType(runtime("L" + owner + ";", tree, runtimeNs)).getInternalName();
               ENTRIES.computeIfAbsent(runtimeOwner, k -> new ArrayList<>()).add(new Entry(
                  String.valueOf(mod.get("modId")), o.get("name").getAsString(), runtime(o.get("constructor").getAsString(), tree, runtimeNs),
                  INDEXED.contains(owner), o.get("parameters")
               ));
            }
         }
      }
   }

   private static String runtime(String desc, MappingTree tree, String runtimeNs) {
      String mapped = tree == null ? desc : tree.mapDesc(desc, tree.getNamespaceId(Mappings.MOJMAP), tree.getNamespaceId(runtimeNs));
      return Relocation.ACTIVE ? mapped.replace("L" + Relocation.NEOFORGE, "L" + Relocation.PREFIX + Relocation.NEOFORGE) : mapped;
   }

   static void transform(ClassNode node) {
      if (!ENTRIES.containsKey(node.name)) {
         return;
      }

      String array = "[L" + node.name + ";";
      for (MethodNode m : node.methods) {
         if (m.name.equals("<clinit>")) {
            for (AbstractInsnNode insn : m.instructions.toArray()) {
               if (insn.getOpcode() == Opcodes.PUTSTATIC && insn instanceof FieldInsnNode f && f.owner.equals(node.name) && f.desc.equals(array)
                  && insn.getPrevious() instanceof MethodInsnNode values && values.owner.equals(node.name) && values.desc.equals("()" + array)) {
                  InsnList call = new InsnList();
                  call.add(new LdcInsnNode(Type.getObjectType(node.name)));
                  call.add(new MethodInsnNode(
                     Opcodes.INVOKESTATIC, Type.getInternalName(EnumExtender.class), "extend", "([Ljava/lang/Object;Ljava/lang/Class;)[Ljava/lang/Object;", false
                  ));
                  call.add(new TypeInsnNode(Opcodes.CHECKCAST, array));
                  m.instructions.insertBefore(insn, call);
                  m.maxStack = Math.max(m.maxStack, 2);
                  return;
               }
            }
         }
      }

      NeoBridge.LOG.error("Enum {}: nao se encontrou onde juntar as constantes dos mods", RuntimeNames.readable(node.name));
   }

   /** Chamado pelo proprio enum, a meio do seu arranque: as constantes do jogo mais as dos mods. */
   public static Object[] extend(Object[] vanilla, Class<?> type) {
      List<Object> all = new ArrayList<>(Arrays.asList(vanilla));
      for (Entry e : ENTRIES.getOrDefault(type.getName().replace('.', '/'), List.of())) {
         try {
            all.add(create(type, e, all.size()));
         } catch (Throwable t) {
            NeoBridge.LOG.error("Mod {}: a constante {} do enum {} nao foi criada", e.mod, e.name, RuntimeNames.readable(type.getName()), t);
         }
      }

      return all.toArray((Object[])Array.newInstance(type, 0));
   }

   private static Object create(Class<?> type, Entry e, int ordinal) throws Throwable {
      ClassLoader loader = type.getClassLoader();
      Class<?>[] wanted = MethodType.fromMethodDescriptorString(e.desc, loader).parameterArray();
      Object[] values = new Object[wanted.length];
      EnumProxy<?> proxy = null;
      if (e.params instanceof JsonArray constants) {
         for (int i = 0; i < values.length; i++) {
            values[i] = constant(constants.get(i), wanted[i]);
         }
      } else {
         JsonObject ref = e.params.getAsJsonObject();
         Class<?> owner = Class.forName(ref.get("class").getAsString().replace('/', '.'), true, loader);
         if (ref.has("field")) {
            Field f = owner.getDeclaredField(ref.get("field").getAsString());
            f.setAccessible(true);
            proxy = (EnumProxy<?>)f.get(null);
         }

         Method m = proxy != null ? null : owner.getDeclaredMethod(ref.get("method").getAsString(), int.class, Class.class);
         if (m != null) {
            m.setAccessible(true);
         }

         for (int i = 0; i < values.length; i++) {
            values[i] = i == 0 && e.indexed ? null : proxy != null ? proxy.getParameter(i) : m.invoke(null, i, wanted[i]);
         }
      }

      if (e.indexed) {
         values[0] = ordinal;
      }

      Constructor<?> best = null;
      int shared = -1;
      for (Constructor<?> c : type.getDeclaredConstructors()) {
         Class<?>[] have = Arrays.copyOfRange(c.getParameterTypes(), 2, c.getParameterCount());
         if (Arrays.equals(have, wanted)) {
            best = c;
            shared = wanted.length;
            break;
         }

         // o do NeoForge so muda o ultimo argumento: ou nao existe no vanilla, ou la e de outro tipo
         int same = wanted.length - 1;
         if (same >= 0 && have.length >= same && have.length <= wanted.length && Arrays.equals(have, 0, same, wanted, 0, same)) {
            best = c;
            shared = same;
         }
      }

      if (best == null) {
         throw new NoSuchMethodException(e.desc);
      }

      List<Object> args = new ArrayList<>(List.of(e.name, ordinal));
      args.addAll(Arrays.asList(values).subList(0, shared));
      if (args.size() < best.getParameterCount()) {
         // o Rarity: o NeoForge tambem da a primeira cor (preto), que ninguem ve porque vale o estilo do mod
         args.add(best.getParameterTypes()[args.size()].getEnumConstants()[0]);
      }

      best.setAccessible(true);
      Object made = MethodHandles.lookup().unreflectConstructor(best).invokeWithArguments(args);
      EXTRA.put(made, shared < values.length ? values[shared] : null);
      if (proxy != null) {
         setValue(proxy, made);
      }

      return made;
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void setValue(EnumProxy proxy, Object made) {
      proxy.setValue((Enum)made);
   }

   private static Object constant(JsonElement v, Class<?> type) {
      if (v.isJsonNull()) {
         return null;
      } else if (type == int.class) {
         return v.getAsInt();
      } else if (type == boolean.class) {
         return v.getAsBoolean();
      } else if (type == float.class) {
         return v.getAsFloat();
      } else if (type == double.class) {
         return v.getAsDouble();
      } else if (type == long.class) {
         return v.getAsLong();
      } else if (type == byte.class) {
         return v.getAsByte();
      } else if (type == short.class) {
         return v.getAsShort();
      } else {
         return type == char.class ? (Object)v.getAsString().charAt(0) : v.getAsString();
      }
   }

   /** Esta constante foi um mod que a juntou? */
   public static boolean isAdded(Object constant) {
      return EXTRA.containsKey(constant);
   }

   /** O argumento que so o construtor do NeoForge tem, ou null. */
   public static Object extra(Object constant) {
      return EXTRA.get(constant);
   }
}
