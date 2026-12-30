/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml;

import java.util.List;
import java.util.stream.Collectors;

public class LoadingFailedException extends RuntimeException {
   private final List<ModLoadingException> loadingExceptions;

   public LoadingFailedException(List<ModLoadingException> loadingExceptions) {
      this.loadingExceptions = loadingExceptions;
   }

   public List<ModLoadingException> getErrors() {
      return this.loadingExceptions;
   }

   @Override
   public String getMessage() {
      return "Loading errors encountered: "
         + this.loadingExceptions.stream().<CharSequence>map(ModLoadingException::getMessage).collect(Collectors.joining(",\n\t", "[\n\t", "\n]"));
   }
}
