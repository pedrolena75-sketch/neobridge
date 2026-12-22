package net.neoforged.neoforge.registries.datamaps;

import org.jetbrains.annotations.Nullable;

/**
 * Um objeto de registo (normalmente um Holder) a que se podem pendurar data maps.
 * O valor por omissao e nulo, como no NeoForge: quem quiser dados a serio sobrepoe o metodo.
 */
public interface IWithData<R> {
   @Nullable
   default <T> T getData(DataMapType<R, T> type) {
      return null;
   }
}
