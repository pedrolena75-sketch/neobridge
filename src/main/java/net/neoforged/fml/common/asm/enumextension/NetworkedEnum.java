/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.common.asm.enumextension;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Ponte: marca um enum estendido como coisa que viaja na rede, e de que lado tem de bater certo. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface NetworkedEnum {
   NetworkCheck value();

   enum NetworkCheck {
      CLIENTBOUND,
      SERVERBOUND,
      BIDIRECTIONAL
   }
}
