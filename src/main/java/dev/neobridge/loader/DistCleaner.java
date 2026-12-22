package dev.neobridge.loader;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Equivalente ao RuntimeDistCleaner do FML: no servidor dedicado remove campos, metodos e interfaces marcados com
 * {@code @OnlyIn(Dist.CLIENT)}. Sem isto, classes comuns com metodos so-cliente (ex.: itens do Create que usam
 * LocalPlayer) falham na verificacao da JVM por referirem classes que o servidor nao tem.
 */
public final class DistCleaner {
   private static final String ONLY_IN = "Lnet/neoforged/api/distmarker/OnlyIn;";
   private static final String ONLY_INS = "Lnet/neoforged/api/distmarker/OnlyIns;";
   private static final String MARKER = "net/neoforged/api/distmarker/OnlyIn";

   private DistCleaner() {
   }

   public static byte[] stripClient(byte[] bytes) {
      if (!new String(bytes, StandardCharsets.ISO_8859_1).contains(MARKER)) {
         return bytes;
      }

      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      boolean changed = false;
      changed |= node.methods.removeIf(m -> isClientOnly(m.visibleAnnotations) || isClientOnly(m.invisibleAnnotations));
      changed |= node.fields.removeIf(f -> isClientOnly(f.visibleAnnotations) || isClientOnly(f.invisibleAnnotations));
      changed |= stripInterfaces(node, node.visibleAnnotations) | stripInterfaces(node, node.invisibleAnnotations);
      if (changed) {
         removeOrphanSynthetics(node);
      }
      if (!changed) {
         return bytes;
      }

      ClassWriter writer = new ClassWriter(0);
      node.accept(writer);
      return writer.toByteArray();
   }

   /** Lambdas dos metodos removidos ficam orfaos e referem classes de cliente; remove-os ate estabilizar. */
   private static void removeOrphanSynthetics(ClassNode node) {
      boolean removed = true;
      while (removed) {
         Set<String> used = new HashSet<>();
         for (MethodNode m : node.methods) {
            for (AbstractInsnNode insn : m.instructions) {
               if (insn instanceof MethodInsnNode call && call.owner.equals(node.name)) {
                  used.add(call.name + call.desc);
               } else if (insn instanceof InvokeDynamicInsnNode indy) {
                  for (Object arg : indy.bsmArgs) {
                     if (arg instanceof Handle h && h.getOwner().equals(node.name)) {
                        used.add(h.getName() + h.getDesc());
                     }
                  }
               }
            }
         }

         removed = node.methods.removeIf(
            m -> (m.access & Opcodes.ACC_SYNTHETIC) != 0 && (m.access & Opcodes.ACC_PRIVATE) != 0 && m.name.startsWith("lambda$") && !used.contains(m.name + m.desc)
         );
      }
   }

   private static boolean isClientOnly(List<AnnotationNode> annotations) {
      if (annotations != null) {
         for (AnnotationNode a : annotations) {
            if (ONLY_IN.equals(a.desc) && isClient(a) && value(a, "_interface") == null) {
               return true;
            }
         }
      }

      return false;
   }

   /** {@code @OnlyIn(value = CLIENT, _interface = X.class)} na classe remove so a interface X. */
   private static boolean stripInterfaces(ClassNode node, List<AnnotationNode> annotations) {
      if (annotations == null) {
         return false;
      }

      boolean changed = false;
      for (AnnotationNode a : annotations) {
         if (ONLY_IN.equals(a.desc)) {
            changed |= stripInterface(node, a);
         } else if (ONLY_INS.equals(a.desc) && value(a, "value") instanceof List<?> list) {
            for (Object o : list) {
               if (o instanceof AnnotationNode inner) {
                  changed |= stripInterface(node, inner);
               }
            }
         }
      }

      return changed;
   }

   private static boolean stripInterface(ClassNode node, AnnotationNode a) {
      return isClient(a) && value(a, "_interface") instanceof Type itf && node.interfaces.remove(itf.getInternalName());
   }

   private static boolean isClient(AnnotationNode a) {
      return value(a, "value") instanceof String[] e && "CLIENT".equals(e[1]);
   }

   private static Object value(AnnotationNode a, String key) {
      if (a.values != null) {
         for (int i = 0; i + 1 < a.values.size(); i += 2) {
            if (key.equals(a.values.get(i))) {
               return a.values.get(i + 1);
            }
         }
      }

      return null;
   }
}
