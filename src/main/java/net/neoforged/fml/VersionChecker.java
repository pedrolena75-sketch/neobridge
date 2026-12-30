/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.Map;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ComparableVersion;

// O NeoBridge nao consulta servidores de atualizacao: o resultado e sempre "sem verificacao".
public final class VersionChecker {
   private static final VersionChecker.CheckResult PENDING = new VersionChecker.CheckResult(VersionChecker.Status.PENDING, null, Map.of(), null);

   private VersionChecker() {
   }

   public static VersionChecker.CheckResult getResult(IModInfo mod) {
      return PENDING;
   }

   public record CheckResult(VersionChecker.Status status, ComparableVersion target, Map<ComparableVersion, String> changes, String url) {
   }

   public enum Status {
      PENDING,
      FAILED,
      UP_TO_DATE,
      OUTDATED,
      AHEAD,
      BETA,
      BETA_OUTDATED;

      public boolean shouldDraw() {
         return this == OUTDATED || this == BETA_OUTDATED;
      }

      public boolean isAnimated() {
         return this.shouldDraw();
      }

      public int getSheetOffset() {
         return this.shouldDraw() ? this.ordinal() : 0;
      }
   }
}
