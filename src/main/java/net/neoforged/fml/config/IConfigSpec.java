/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;

public interface IConfigSpec {
   boolean isEmpty();

   /** Do Forge. */
   default IConfigSpec self() {
      return this;
   }

   default void validateSpec(ModConfig config) {
   }

   // as formas do Forge recebem o ficheiro ja aberto; uma especificacao feita para la so tem essas
   default boolean isCorrect(CommentedConfig config) {
      return true;
   }

   default void acceptConfig(CommentedConfig config) {
   }

   default boolean isCorrect(UnmodifiableCommentedConfig config) {
      return !(config instanceof CommentedConfig open) || this.isCorrect(open);
   }

   default void correct(CommentedConfig config) {
      // no Forge devolve um int, por isso e outro metodo para o Java
      for (java.lang.reflect.Method m : this.getClass().getMethods()) {
         if (m.getName().equals("correct") && m.getReturnType() == int.class && m.getParameterCount() == 1 && m.getParameterTypes()[0] == CommentedConfig.class) {
            try {
               m.invoke(this, config);
            } catch (ReflectiveOperationException e) {
               throw new IllegalStateException("correct do Forge falhou em " + this.getClass().getName(), e);
            }

            return;
         }
      }
   }

   default void afterReload() {
   }

   default void acceptConfig(ILoadedConfig config) {
      this.acceptConfig(config == null ? (CommentedConfig)null : config.config());
      this.afterReload();
   }

   interface ILoadedConfig {
      CommentedConfig config();

      void save();
   }
}
