/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.Arrays;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Ponte do NeoBridge para o ModLoadingIssue do FML, que vive no repositorio FancyModLoader, nao no do NeoForge.
 * Escrito a mao como os outros 38 ficheiros fml deste projeto, em vez de arrastar o FML inteiro (que traz
 * securemodules e bootstraplauncher atras).
 *
 * <p>No NeoBridge quem carrega os mods e o Fabric, por isso estes avisos nao vem do caminho do FML: sao so
 * recolhidos para que os ecras e o codigo da API deles compilem e funcionem contra a mesma forma.
 */
public record ModLoadingIssue(Severity severity, String translationKey, List<Object> translationArgs,
      @Nullable Throwable cause, @Nullable String affectedModId) {

   public enum Severity { WARNING, ERROR }

   public static ModLoadingIssue error(String translationKey, Object... args) {
      return new ModLoadingIssue(Severity.ERROR, translationKey, List.of(args), null, null);
   }

   public static ModLoadingIssue warning(String translationKey, Object... args) {
      return new ModLoadingIssue(Severity.WARNING, translationKey, List.of(args), null, null);
   }

   public ModLoadingIssue withAffectedMod(net.neoforged.neoforgespi.language.IModInfo mod) {
      return new ModLoadingIssue(this.severity, this.translationKey, this.translationArgs, this.cause,
            mod == null ? null : String.valueOf(mod));
   }

   public ModLoadingIssue withAffectedModId(String modId) {
      return new ModLoadingIssue(this.severity, this.translationKey, this.translationArgs, this.cause, modId);
   }

   public ModLoadingIssue withCause(Throwable cause) {
      return new ModLoadingIssue(this.severity, this.translationKey, this.translationArgs, cause, this.affectedModId);
   }
}
