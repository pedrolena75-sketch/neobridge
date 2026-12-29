package dev.neobridge.loader;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.Remapper;

/**
 * O compilador do Kotlin guarda na anotacao Metadata (d2) os tipos de cada membro em texto, e o kotlin-reflect procura as
 * classes por esses nomes: sem os traduzir, o Fzzy Config nao conseguia ler nenhuma config que tocasse no ServerPlayer.
 */
final class KotlinMetadata extends ClassVisitor {
   private static final Pattern TYPE = Pattern.compile("L[\\w/$]+;");
   private final Remapper remapper;

   KotlinMetadata(ClassVisitor next, Remapper remapper) {
      super(Opcodes.ASM9, next);
      this.remapper = remapper;
   }

   @Override
   public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
      AnnotationVisitor next = super.visitAnnotation(descriptor, visible);
      return next != null && descriptor.equals("Lkotlin/Metadata;") ? new Strings(next) : next;
   }

   private final class Strings extends AnnotationVisitor {
      Strings(AnnotationVisitor next) {
         super(Opcodes.ASM9, next);
      }

      @Override
      public AnnotationVisitor visitArray(String name) {
         AnnotationVisitor next = super.visitArray(name);
         return next != null && "d2".equals(name) ? new Strings(next) : next;
      }

      @Override
      public void visit(String name, Object value) {
         super.visit(name, name == null && value instanceof String text
            ? TYPE.matcher(text).replaceAll(m -> Matcher.quoteReplacement(KotlinMetadata.this.remapper.mapDesc(m.group())))
            : value);
      }
   }
}
