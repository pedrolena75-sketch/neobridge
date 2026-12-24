package net.neoforged.fml;

import java.util.function.Supplier;

/** Ponte: o FML junta linhas proprias ao relatorio de sistema dos crash reports. */
public interface ISystemReportExtender extends Supplier<String> {
   String getLabel();

   default boolean isActive() {
      return true;
   }
}
