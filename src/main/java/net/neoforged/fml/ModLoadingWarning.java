/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml;

import java.util.List;
import net.neoforged.neoforgespi.language.IModInfo;

public class ModLoadingWarning {
   private final IModInfo mod;
   private final String key;
   private final List<Object> args;

   public ModLoadingWarning(IModInfo mod, ModLoadingStage stage, String key, Object... args) {
      this.mod = mod;
      this.key = key;
      this.args = List.of(args);
   }

   public String formatToString() {
      return this.neobridge$issue().toString();
   }

   ModLoadingIssue neobridge$issue() {
      return ModLoadingIssue.warning(this.key, this.args.toArray()).withAffectedMod(this.mod);
   }
}
