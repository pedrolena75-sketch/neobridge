/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.modscan;

public final class ModAnnotation {
   private ModAnnotation() {
   }

   public record EnumHolder(String desc, String value) {
      public String getDesc() {
         return this.desc;
      }

      public String getValue() {
         return this.value;
      }
   }
}
