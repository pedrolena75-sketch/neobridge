/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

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
   private final List<IModFileInfo> modFiles;

   public ModFileScanData(Set<ModFileScanData.AnnotationData> annotations, Set<ModFileScanData.ClassData> classes, List<IModFileInfo> modFiles) {
      this.annotations = annotations;
      this.classes = classes;
      this.modFiles = modFiles;
   }

   public Set<ModFileScanData.AnnotationData> getAnnotations() {
      return Collections.unmodifiableSet(this.annotations);
   }

   public Set<ModFileScanData.ClassData> getClasses() {
      return Collections.unmodifiableSet(this.classes);
   }

   public java.util.stream.Stream<ModFileScanData.AnnotationData> getAnnotatedBy(Class<? extends java.lang.annotation.Annotation> type, ElementType elementType) {
      Type wanted = Type.getType(type);
      return this.annotations.stream().filter(data -> data.targetType == elementType && data.annotationType.equals(wanted));
   }

   public List<IModFileInfo> getIModInfoData() {
      return this.modFiles;
   }

   public record AnnotationData(Type annotationType, ElementType targetType, Type clazz, String memberName, Map<String, Object> annotationData) {
   }

   public record ClassData(Type clazz, Type parent, Set<Type> interfaces) {
   }
}
