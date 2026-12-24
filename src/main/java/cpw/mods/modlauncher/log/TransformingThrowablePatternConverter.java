package cpw.mods.modlauncher.log;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Ponte: o ModLauncher reescreve aqui os rastos de pilha para esconder as camadas dele. No NeoBridge essas camadas
 * nao existem, por isso devolve-se o rasto tal e qual -- que e mais informacao, nao menos.
 */
public final class TransformingThrowablePatternConverter {
   private TransformingThrowablePatternConverter() {}

   public static String generateEnhancedStackTrace(Throwable throwable) {
      if (throwable == null) {
         return "";
      }
      StringWriter sw = new StringWriter();
      try (PrintWriter pw = new PrintWriter(sw)) {
         throwable.printStackTrace(pw);
      }
      return sw.toString();
   }
}
