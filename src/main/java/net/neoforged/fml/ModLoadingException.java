/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.List;

/** Ponte: o ModLoadingException do FML. Ver ModLoadingIssue. */
public class ModLoadingException extends RuntimeException {
   private final List<ModLoadingIssue> issues;

   public ModLoadingException(List<ModLoadingIssue> issues) {
      super("Houve " + issues.size() + " problema(s) a carregar mods");
      this.issues = List.copyOf(issues);
   }

   public ModLoadingException(ModLoadingIssue issue) {
      this(List.of(issue));
   }

   public List<ModLoadingIssue> getIssues() {
      return this.issues;
   }
}
