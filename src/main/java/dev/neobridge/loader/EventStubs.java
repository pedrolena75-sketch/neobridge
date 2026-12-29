package dev.neobridge.loader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Gera classes vazias para APIs do NeoForge que o NeoBridge ainda nao emula, para que os mods carreguem em vez de
 * falharem com NoClassDefFoundError ao arrancar (ex.: classes so usadas em datagen, mas referenciadas por
 * inicializadores estaticos). So falha o codigo que realmente usar a API em falta.
 *
 * <p>Eventos estendem a classe externa quando ela existe (ScreenEvent$Opening estende ScreenEvent). Para as
 * restantes, o uso no bytecode dos mods decide se o stub e interface ou classe.
 */
public final class EventStubs {
   private static final String EVENT = "net/neoforged/bus/api/Event";

   private EventStubs() {
   }

   public static boolean isEventLike(String internalName) {
      if (!internalName.startsWith("net/neoforged/")) {
         return false;
      }

      String simple = internalName.substring(internalName.lastIndexOf('/') + 1);
      String outer = simple.contains("$") ? simple.substring(0, simple.indexOf('$')) : simple;
      String inner = simple.substring(simple.lastIndexOf('$') + 1);
      return outer.endsWith("Event") || inner.endsWith("Event");
   }

   /**
    * @param missing nomes com pontos, como reportados por JarPatcher.findMissingApis
    * @param modJars jars dos mods, usados para deduzir se cada classe em falta e uma interface
    */
   public static Set<String> generate(Collection<String> missing, Path output, ClassLoader provided, Collection<Path> modJars) throws IOException {
      Set<String> stubs = new TreeSet<>();
      for (String dotted : missing) {
         if (dotted.startsWith("net.neoforged.")) {
            stubs.add(dotted.replace('.', '/'));
         }
      }

      Files.deleteIfExists(output);
      if (stubs.isEmpty()) {
         return Set.of();
      }

      Set<String> interfaces = findInterfaceUsage(stubs::contains, modJars);
      Map<String, Usage> usage = findSpecialUsage(stubs, modJars);
      try (OutputStream fileOut = new java.io.BufferedOutputStream(Files.newOutputStream(output), 1 << 16); JarOutputStream out = new JarOutputStream(fileOut)) {
         for (String name : stubs) {
            boolean isInterface = interfaces.contains(name);
            Usage used = usage.getOrDefault(name, new Usage());
            int access = isInterface ? Opcodes.ACC_PUBLIC | Opcodes.ACC_INTERFACE | Opcodes.ACC_ABSTRACT : Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER;
            if (!isInterface && isEventLike(name) && !used.constructed) {
               access |= Opcodes.ACC_ABSTRACT;
            }

            String superName = isInterface ? "java/lang/Object" : superFor(name, stubs, provided);
            ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            cw.visit(Opcodes.V21, access, name, null, superName, null);
            if (name.contains("$")) {
               String outer = name.substring(0, name.lastIndexOf('$'));
               int innerAccess = (access & ~Opcodes.ACC_SUPER) | Opcodes.ACC_STATIC;
               cw.visitInnerClass(name, outer, name.substring(name.lastIndexOf('$') + 1), innerAccess);
            }

            if (!isInterface) {
               // construtores que os mods usam (new X(...) e super(...) de subclasses); sem eles era NoSuchMethodError
               boolean superHasEmpty = stubs.contains(superName) || hasEmptyConstructor(superName, provided);
               Set<String> ctors = new TreeSet<>(used.constructors);
               ctors.add("()V");
               for (String desc : ctors) {
                  writeConstructor(cw, superName, desc, superHasEmpty);
               }

               // super.metodo() de subclasses: o invokedynamic do tempo real nao cobre invokespecial
               for (String member : used.specialMethods) {
                  int split = member.indexOf('(');
                  writeDefaultMethod(cw, name, member.substring(0, split), member.substring(split));
               }
            }

            cw.visitEnd();
            out.putNextEntry(new JarEntry(name + ".class"));
            out.write(cw.toByteArray());
            out.closeEntry();
         }
      }

      // os mods traduzidos apontam para as classes NeoForge relocadas: as vazias tambem vao para la
      Relocation.relocateJar(output);
      Set<String> dottedStubs = new TreeSet<>();
      stubs.forEach(s -> dottedStubs.add(s.replace('/', '.')));
      return dottedStubs;
   }

   /**
    * Servidor dedicado: interfaces so-cliente (BakedModel, VertexConsumer...) recebem interfaces vazias. O verificador
    * da JVM carrega o tipo de destino para ver se e interface ao ligar classes comuns que tambem tem lambdas de
    * cliente (ex.: CreateRegistrate devolve um CTModel como BakedModel); sem a classe, o mod inteiro falha. Classes
    * so-cliente nao sao criadas, para nao enganar mods que testam se estao no cliente.
    *
    * @param modJars jars ja remapeados para os nomes de execucao
    */
   public static Set<String> generateClientInterfaces(Path output, ClassLoader game, Collection<Path> modJars) throws IOException {
      Files.deleteIfExists(output);
      Set<String> found = new TreeSet<>(findInterfaceUsage(
         name -> (name.startsWith("net/minecraft/") || name.startsWith("com/mojang/blaze3d/")) && game.getResource(name + ".class") == null,
         modJars
      ));
      if (found.isEmpty()) {
         return found;
      }

      try (OutputStream fileOut = new java.io.BufferedOutputStream(Files.newOutputStream(output), 1 << 16); JarOutputStream out = new JarOutputStream(fileOut)) {
         for (String name : found) {
            int access = Opcodes.ACC_PUBLIC | Opcodes.ACC_INTERFACE | Opcodes.ACC_ABSTRACT;
            ClassWriter cw = new ClassWriter(0);
            cw.visit(Opcodes.V21, access, name, null, "java/lang/Object", null);
            if (name.contains("$")) {
               cw.visitInnerClass(name, name.substring(0, name.lastIndexOf('$')), name.substring(name.lastIndexOf('$') + 1), access | Opcodes.ACC_STATIC);
            }

            cw.visitEnd();
            out.putNextEntry(new JarEntry(name + ".class"));
            out.write(cw.toByteArray());
            out.closeEntry();
         }
      }

      return found;
   }

   static final class Usage {
      final Set<String> constructors = new TreeSet<>();
      final Set<String> specialMethods = new TreeSet<>();
      boolean constructed;
   }

   /** Construtores e chamadas invokespecial a classes em falta, mais quais sao instanciadas com new. */
   private static Map<String, Usage> findSpecialUsage(Set<String> stubs, Collection<Path> modJars) {
      Map<String, Usage> found = new HashMap<>();
      for (Path jarPath : modJars) {
         try (JarFile jar = new JarFile(jarPath.toFile())) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
               JarEntry entry = entries.nextElement();
               if (!entry.getName().endsWith(".class") || entry.getName().startsWith("META-INF/")) {
                  continue;
               }

               try (InputStream in = jar.getInputStream(entry)) {
                  // os jars traduzidos ja tem os nomes relocados; os stubs sao procurados pelos originais
                  new ClassReader(in.readAllBytes()).accept(Relocation.restoring(new ClassVisitor(Opcodes.ASM9) {
                     @Override
                     public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                        return new MethodVisitor(Opcodes.ASM9) {
                           @Override
                           public void visitTypeInsn(int opcode, String type) {
                              if (opcode == Opcodes.NEW && stubs.contains(type)) {
                                 found.computeIfAbsent(type, k -> new Usage()).constructed = true;
                              }
                           }

                           @Override
                           public void visitMethodInsn(int opcode, String owner, String mName, String mDesc, boolean isInterface) {
                              if (opcode != Opcodes.INVOKESPECIAL || !stubs.contains(owner)) {
                                 return;
                              }

                              Usage u = found.computeIfAbsent(owner, k -> new Usage());
                              if ("<init>".equals(mName)) {
                                 u.constructors.add(mDesc);
                              } else {
                                 u.specialMethods.add(mName + mDesc);
                              }
                           }
                        };
                     }
                  }), ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
               }
            }
         } catch (IOException ignored) {
         }
      }

      return found;
   }

   private static boolean hasEmptyConstructor(String className, ClassLoader provided) {
      if ("java/lang/Object".equals(className)) {
         return true;
      }

      try (InputStream in = Relocation.resource(provided, className)) {
         if (in == null) {
            return false;
         }

         boolean[] found = {false};
         new ClassReader(in.readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
               if ("<init>".equals(name) && "()V".equals(descriptor) && (access & Opcodes.ACC_PRIVATE) == 0) {
                  found[0] = true;
               }

               return null;
            }
         }, ClassReader.SKIP_CODE);
         return found[0];
      } catch (IOException e) {
         return false;
      }
   }

   /** Construtor que ignora os argumentos; se a classe-mae nao tem construtor vazio, avisa com uma excecao clara. */
   private static void writeConstructor(ClassWriter cw, String superName, String desc, boolean superHasEmpty) {
      MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", desc, null, null);
      mv.visitCode();
      if (superHasEmpty) {
         mv.visitVarInsn(Opcodes.ALOAD, 0);
         mv.visitMethodInsn(Opcodes.INVOKESPECIAL, superName, "<init>", "()V", false);
         mv.visitInsn(Opcodes.RETURN);
      } else {
         mv.visitTypeInsn(Opcodes.NEW, "java/lang/UnsupportedOperationException");
         mv.visitInsn(Opcodes.DUP);
         mv.visitLdcInsn("NeoBridge: construtor de API NeoForge sem emulacao");
         mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/UnsupportedOperationException", "<init>", "(Ljava/lang/String;)V", false);
         mv.visitInsn(Opcodes.ATHROW);
      }

      mv.visitMaxs(0, 0);
      mv.visitEnd();
   }

   /** Metodo que avisa uma vez (LateLink.stubCalled) e devolve o mesmo valor seguro que o tempo real. */
   private static void writeDefaultMethod(ClassWriter cw, String owner, String name, String desc) {
      MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, name, desc, null, null);
      mv.visitCode();
      mv.visitLdcInsn(owner);
      mv.visitLdcInsn(name);
      mv.visitMethodInsn(Opcodes.INVOKESTATIC, "dev/neobridge/runtime/LateLink", "stubCalled", "(Ljava/lang/String;Ljava/lang/String;)V", false);
      org.objectweb.asm.Type ret = org.objectweb.asm.Type.getReturnType(desc);
      switch (ret.getSort()) {
         case org.objectweb.asm.Type.VOID -> mv.visitInsn(Opcodes.RETURN);
         case org.objectweb.asm.Type.BOOLEAN, org.objectweb.asm.Type.CHAR, org.objectweb.asm.Type.BYTE, org.objectweb.asm.Type.SHORT, org.objectweb.asm.Type.INT -> {
            mv.visitInsn(Opcodes.ICONST_0);
            mv.visitInsn(Opcodes.IRETURN);
         }
         case org.objectweb.asm.Type.LONG -> {
            mv.visitInsn(Opcodes.LCONST_0);
            mv.visitInsn(Opcodes.LRETURN);
         }
         case org.objectweb.asm.Type.FLOAT -> {
            mv.visitInsn(Opcodes.FCONST_0);
            mv.visitInsn(Opcodes.FRETURN);
         }
         case org.objectweb.asm.Type.DOUBLE -> {
            mv.visitInsn(Opcodes.DCONST_0);
            mv.visitInsn(Opcodes.DRETURN);
         }
         default -> {
            mv.visitLdcInsn(ret);
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitLdcInsn(org.objectweb.asm.Type.getObjectType(owner));
            mv.visitMethodInsn(
               Opcodes.INVOKESTATIC, "dev/neobridge/runtime/LateLink", "defaultValue", "(Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;", false
            );
            mv.visitTypeInsn(Opcodes.CHECKCAST, ret.getInternalName());
            mv.visitInsn(Opcodes.ARETURN);
         }
      }

      mv.visitMaxs(0, 0);
      mv.visitEnd();
   }

   /** Classes em falta que os mods tratam como interface (implements, invokeinterface ou handle de interface). */
   private static Set<String> findInterfaceUsage(java.util.function.Predicate<String> candidates, Collection<Path> modJars) {
      Set<String> found = new HashSet<>();
      for (Path jarPath : modJars) {
         try (JarFile jar = new JarFile(jarPath.toFile())) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
               JarEntry entry = entries.nextElement();
               if (!entry.getName().endsWith(".class") || entry.getName().startsWith("META-INF/")) {
                  continue;
               }

               try (InputStream in = jar.getInputStream(entry)) {
                  new ClassReader(in.readAllBytes()).accept(Relocation.restoring(new ClassVisitor(Opcodes.ASM9) {
                     @Override
                     public void visit(int version, int access, String name, String signature, String superName, String[] itfs) {
                        if (itfs != null) {
                           for (String itf : itfs) {
                              if (candidates.test(itf)) {
                                 found.add(itf);
                              }
                           }
                        }
                     }

                     @Override
                     public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                        return new MethodVisitor(Opcodes.ASM9) {
                           @Override
                           public void visitMethodInsn(int opcode, String owner, String mName, String mDesc, boolean isInterface) {
                              if (isInterface && candidates.test(owner)) {
                                 found.add(owner);
                              }
                           }

                           @Override
                           public void visitInvokeDynamicInsn(String n, String d, Handle bsm, Object... args) {
                              for (Object arg : args) {
                                 if (arg instanceof Handle h && h.isInterface() && candidates.test(h.getOwner())) {
                                    found.add(h.getOwner());
                                 }
                              }

                              // o tipo funcional de uma lambda e a interface devolvida pelo invokedynamic
                              String ret = org.objectweb.asm.Type.getReturnType(d).getInternalName();
                              if (candidates.test(ret)) {
                                 found.add(ret);
                              }
                           }
                        };
                     }
                  }), ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
               }
            }
         } catch (IOException ignored) {
         }
      }

      return found;
   }

   private static String superFor(String name, Set<String> stubs, ClassLoader provided) {
      if (!isEventLike(name)) {
         return "java/lang/Object";
      }

      if (!name.contains("$")) {
         return EVENT;
      }

      String outer = name.substring(0, name.lastIndexOf('$'));
      if (stubs.contains(outer)) {
         return isEventLike(outer) ? outer : EVENT;
      }

      try (InputStream in = Relocation.resource(provided, outer)) {
         if (in != null) {
            int access = new ClassReader(in.readAllBytes()).getAccess();
            if ((access & (Opcodes.ACC_INTERFACE | Opcodes.ACC_FINAL)) == 0) {
               return outer;
            }
         }
      } catch (IOException ignored) {
      }

      return EVENT;
   }
}
