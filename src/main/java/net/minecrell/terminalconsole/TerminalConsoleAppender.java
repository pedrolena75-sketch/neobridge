package net.minecrell.terminalconsole;

import org.jline.reader.LineReader;
import org.jline.terminal.Terminal;

/**
 * Ponte: o appender de consola que o NeoForge usa para o completar de comandos no terminal do servidor. O Fabric nao
 * o traz; sem terminal, getTerminal() da null e o codigo que o usa ja trata disso.
 */
public final class TerminalConsoleAppender {
   private TerminalConsoleAppender() {}

   public static Terminal getTerminal() {
      return null;
   }

   public static void setReader(LineReader reader) {}
}
