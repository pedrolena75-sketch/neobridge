package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import net.neoforged.fml.loading.modscan.ModAnnotation;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

/** Gera o ModFileScanData (anotacoes de classe, metodo e campo) que o FML entrega aos mods. */
public final class AnnotationScanner {
   private AnnotationScanner() {
   }

   public static ModFileScanData scan(LoadedJar jar, List<IModFileInfo> files) {
      List<ModFileScanData.AnnotationData> annotations = new ArrayList<>();
      Set<ModFileScanData.ClassData> classes = new LinkedHashSet<>();

      try (JarFile file = new JarFile(jar.runtimeJar().toFile())) {
         Enumeration<JarEntry> entries = file.entries();

         while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            if (entry.getName().endsWith(".class") && !entry.getName().startsWith("META-INF/")) {
               try (InputStream in = file.getInputStream(entry)) {
                  scanClass(new ClassReader(in.readAllBytes()), annotations, classes);
               }
            }
         }
      } catch (IOException e) {
         NeoBridge.LOG.error("Falha ao ler anotacoes de {}", jar.runtimeJar().getFileName(), e);
      }

      // o Set so e montado no fim: os mapas de valores das anotacoes mudam o hashCode enquanto sao preenchidos
      return new ModFileScanData(new LinkedHashSet<>(annotations), classes, files);
   }

   private static void scanClass(ClassReader reader, List<ModFileScanData.AnnotationData> out, Set<ModFileScanData.ClassData> classes) {
      Type clazz = Type.getObjectType(reader.getClassName());
      Set<Type> interfaces = new HashSet<>();
      for (String itf : reader.getInterfaces()) {
         interfaces.add(Type.getObjectType(itf));
      }

      classes.add(new ModFileScanData.ClassData(clazz, reader.getSuperName() == null ? null : Type.getObjectType(reader.getSuperName()), interfaces));
      reader.accept(new ClassVisitor(Opcodes.ASM9) {
         @Override
         public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
            return collector(descriptor, ElementType.TYPE, clazz, clazz.getClassName(), out);
         }

         @Override
         public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
            return new FieldVisitor(Opcodes.ASM9) {
               @Override
               public AnnotationVisitor visitAnnotation(String annDesc, boolean visible) {
                  return collector(annDesc, ElementType.FIELD, clazz, name, out);
               }
            };
         }

         @Override
         public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            return new MethodVisitor(Opcodes.ASM9) {
               @Override
               public AnnotationVisitor visitAnnotation(String annDesc, boolean visible) {
                  return collector(annDesc, ElementType.METHOD, clazz, name + descriptor, out);
               }
            };
         }
      }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
   }

   private static AnnotationVisitor collector(String desc, ElementType target, Type clazz, String member, List<ModFileScanData.AnnotationData> out) {
      Map<String, Object> values = new HashMap<>();
      out.add(new ModFileScanData.AnnotationData(Type.getType(desc), target, clazz, member, values));
      return new ValueCollector(values::put);
   }

   private static final class ValueCollector extends AnnotationVisitor {
      private final java.util.function.BiConsumer<String, Object> sink;

      ValueCollector(java.util.function.BiConsumer<String, Object> sink) {
         super(Opcodes.ASM9);
         this.sink = sink;
      }

      @Override
      public void visit(String name, Object value) {
         this.sink.accept(name, value);
      }

      @Override
      public void visitEnum(String name, String descriptor, String value) {
         this.sink.accept(name, new ModAnnotation.EnumHolder(descriptor, value));
      }

      @Override
      public AnnotationVisitor visitArray(String name) {
         List<Object> list = new ArrayList<>();
         this.sink.accept(name, list);
         return new ValueCollector((n, v) -> list.add(v));
      }

      @Override
      public AnnotationVisitor visitAnnotation(String name, String descriptor) {
         Map<String, Object> nested = new HashMap<>();
         this.sink.accept(name, nested);
         return new ValueCollector(nested::put);
      }
   }
}
