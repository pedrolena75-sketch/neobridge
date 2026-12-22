package net.neoforged.neoforgespi.language;

import java.lang.annotation.ElementType;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.Type;

public class ModFileScanData {
   private final Set<ModFileScanData.AnnotationData> annotations;
   private final Set<ModFileScanData.ClassData> classes;
   private final List<IModInfo> modInfos;

   public ModFileScanData(Set<ModFileScanData.AnnotationData> annotations, Set<ModFileScanData.ClassData> classes, List<IModInfo> modInfos) {
      this.annotations = annotations;
      this.classes = classes;
      this.modInfos = modInfos;
   }

   public Set<ModFileScanData.AnnotationData> getAnnotations() {
      return Collections.unmodifiableSet(this.annotations);
   }

   public Set<ModFileScanData.ClassData> getClasses() {
      return Collections.unmodifiableSet(this.classes);
   }

   public List<IModInfo> getIModInfoData() {
      return this.modInfos;
   }

   public record AnnotationData(Type annotationType, ElementType targetType, Type clazz, String memberName, Map<String, Object> annotationData) {
   }

   public record ClassData(Type clazz, Type parent, Set<Type> interfaces) {
   }
}
