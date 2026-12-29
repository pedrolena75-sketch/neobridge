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

   void validateSpec(ModConfig config);

   boolean isCorrect(UnmodifiableCommentedConfig config);

   void correct(CommentedConfig config);

   void acceptConfig(ILoadedConfig config);

   interface ILoadedConfig {
      CommentedConfig config();

      void save();
   }
}
