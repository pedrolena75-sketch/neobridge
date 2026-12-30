package dev.neobridge.loader;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import net.fabricmc.mappingio.tree.MappingTree;
import net.fabricmc.tinyremapper.api.TrClass;
import net.fabricmc.tinyremapper.api.TrMethod;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/**
 * Um mod que e Container e RecipeInput ao mesmo tempo escreve um so getItem(int), mas em Fabric cada um dos dois
 * interfaces chama-lhe outra coisa (method_5438 e method_59984). O remapeador escolhe um dos nomes e o outro ficava por
 * implementar: AbstractMethodError ao pousar o alto-forno do Ultimate Car Mod. Cada nome que falta ganha um metodo que
 * chama o que existe.
 */
final class DoubleNames extends ClassVisitor {
   private final TrClass cls;
   private final Index index;
   private final Set<String> written = new HashSet<>();
   private String owner;
   private boolean isInterface;

   DoubleNames(ClassVisitor next, TrClass cls, Index index) {
      super(Opcodes.ASM9, next);
      this.cls = cls;
      this.index = index;
   }

   @Override
   public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
      this.owner = name;
      this.isInterface = (access & Opcodes.ACC_INTERFACE) != 0;
      super.visit(version, access, name, signature, superName, interfaces);
   }

   @Override
   public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
      this.written.add(name + descriptor);
      return super.visitMethod(access, name, descriptor, signature, exceptions);
   }

   @Override
   public void visitEnd() {
      this.index.missing(this.cls).forEach((key, names) -> {
         int paren = key.indexOf('(');
         String desc = this.cls.getEnvironment().getRemapper().mapMethodDesc(key.substring(paren));
         String real = names.iterator().next();
         names.stream().skip(1).filter(name -> this.written.add(name + desc)).forEach(name -> this.bridge(name, real, desc));
      });
      super.visitEnd();
   }

   private void bridge(String name, String real, String desc) {
      MethodVisitor mv = super.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC, name, desc, null, null);
      mv.visitCode();
      mv.visitVarInsn(Opcodes.ALOAD, 0);
      int slot = 1;
      for (Type arg : Type.getArgumentTypes(desc)) {
         mv.visitVarInsn(arg.getOpcode(Opcodes.ILOAD), slot);
         slot += arg.getSize();
      }

      mv.visitMethodInsn(this.isInterface ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL, this.owner, real, desc, this.isInterface);
      Type ret = Type.getReturnType(desc);
      mv.visitInsn(ret.getOpcode(Opcodes.IRETURN));
      mv.visitMaxs(Math.max(slot, ret.getSize()), slot);
      mv.visitEnd();
   }

   /** Os metodos (nome+descritor do mod) que no Minecraft tem mais de um nome de runtime, conforme a classe. */
   static final class Index {
      private final Set<String> ambiguous = new HashSet<>();
      private final Map<String, String> vanilla = new HashMap<>();
      private final Map<TrClass, Map<String, Set<String>>> names = new ConcurrentHashMap<>();

      Index(MappingTree tree, String from, String to) {
         int f = tree.getNamespaceId(from);
         int t = tree.getNamespaceId(to);
         Map<String, String> first = new HashMap<>();
         for (MappingTree.ClassMapping c : tree.getClasses()) {
            for (MappingTree.MethodMapping m : c.getMethods()) {
               String name = m.getName(f);
               String dst = m.getName(t);
               if (name != null && dst != null && !name.startsWith("<") && c.getName(f) != null) {
                  String key = name + m.getDesc(f);
                  this.vanilla.put(c.getName(f) + "." + key, dst);
                  String other = first.putIfAbsent(key, dst);
                  if (other != null && !other.equals(dst)) {
                     this.ambiguous.add(key);
                  }
               }
            }
         }
      }

      private String nameOf(TrMethod m) {
         String known = this.vanilla.get(m.getOwner().getName() + "." + m.getName() + m.getDesc());
         return known != null ? known : m.getNewName() != null ? m.getNewName() : m.getName();
      }

      /** Todos os nomes pelos quais a classe pode ser chamada, vindos dela e do que estende. */
      private Map<String, Set<String>> names(TrClass c) {
         Map<String, Set<String>> known = this.names.get(c);
         if (known != null) {
            return known;
         }

         Map<String, Set<String>> out = new HashMap<>();
         for (TrClass parent : c.getParents()) {
            this.names(parent).forEach((key, set) -> out.computeIfAbsent(key, k -> new LinkedHashSet<>()).addAll(set));
         }

         for (TrMethod m : c.getMethods()) {
            if (m.isVirtual() && this.ambiguous.contains(m.getName() + m.getDesc())) {
               out.computeIfAbsent(m.getName() + m.getDesc(), k -> new LinkedHashSet<>()).add(this.nameOf(m));
            }
         }

         this.names.put(c, out);
         return out;
      }

      /** metodo -> o nome que existe mesmo, seguido dos que faltam. */
      Map<String, Set<String>> missing(TrClass c) {
         Map<String, Set<String>> out = new HashMap<>();
         this.names(c).forEach((key, all) -> {
            if (all.size() < 2) {
               return;
            }

            Function<TrClass, TrMethod> in = o -> o.getMethod(key.substring(0, key.indexOf('(')), key.substring(key.indexOf('(')));
            TrMethod real = in.apply(c);
            Set<String> have = Set.of();
            if (real == null && c.getSuperClass() != null) {
               have = this.names(c.getSuperClass()).getOrDefault(key, Set.of());
               for (TrClass s = c.getSuperClass(); s != null && real == null; s = s.getSuperClass()) {
                  real = in.apply(s);
               }
            }

            // sem corpo: fica para a subclasse que o escrever
            if (real != null && real.isVirtual() && !real.isAbstract()) {
               Set<String> wanted = new LinkedHashSet<>(Set.of(this.nameOf(real)));
               for (String name : all) {
                  if (!have.contains(name)) {
                     wanted.add(name);
                  }
               }

               if (wanted.size() > 1) {
                  out.put(key, wanted);
               }
            }
         });
         return out;
      }
   }
}
