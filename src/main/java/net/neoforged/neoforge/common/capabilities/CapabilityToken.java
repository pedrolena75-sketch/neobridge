/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.capabilities;

/**
 * Como no Forge: cria-se uma subclasse anonima (new CapabilityToken&lt;IItemHandler&gt;(){}) e o tipo generico diz qual
 * e a capability. O CapabilityManager le esse tipo.
 */
public abstract class CapabilityToken<T> {
   public CapabilityToken() {
   }

   final Class<?> type() {
      java.lang.reflect.Type sup = this.getClass().getGenericSuperclass();
      if (sup instanceof java.lang.reflect.ParameterizedType parameterized) {
         java.lang.reflect.Type arg = parameterized.getActualTypeArguments()[0];
         if (arg instanceof Class<?> cls) {
            return cls;
         }

         if (arg instanceof java.lang.reflect.ParameterizedType inner && inner.getRawType() instanceof Class<?> raw) {
            return raw;
         }
      }

      throw new IllegalStateException("CapabilityToken sem tipo: " + this.getClass());
   }
}
