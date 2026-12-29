/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.common.asm.enumextension;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Os argumentos de uma constante que um mod junta a um enum do jogo e, depois de criada, a propria constante. */
public final class EnumProxy<T extends Enum<T> & IExtensibleEnum> {
   private final Class<T> enumClass;
   private final List<Object> parameters;
   private volatile T enumValue;

   public EnumProxy(Class<T> enumClass, Object... parameters) {
      this(enumClass, Arrays.asList(parameters));
   }

   public EnumProxy(Class<T> enumClass, List<Object> parameters) {
      this.enumClass = enumClass;
      this.parameters = parameters;
   }

   public Object getParameter(int idx) {
      return this.parameters.get(idx);
   }

   public T getValue() {
      if (this.enumValue == null) {
         // e o arranque da classe do enum que cria a constante (EnumExtender)
         this.enumClass.getEnumConstants();
      }

      return Objects.requireNonNull(this.enumValue, "O enum nao tem esta constante: falta no ficheiro enumExtensions do mod?");
   }

   public void setValue(T value) {
      this.enumValue = value;
   }
}
