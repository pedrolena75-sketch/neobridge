package dev.neobridge;

import dev.neobridge.loader.NeoBridgeLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class NeoBridgePreLaunch implements PreLaunchEntrypoint {
   public void onPreLaunch() {
      try {
         NeoBridgeLoader.discoverAndPrepare();
      } catch (java.io.IOException var2) {
         // a causa em linguagem clara (ex.: sem internet na primeira vez); o stack trace fica para depurar
         NeoBridge.LOG.error("Os mods NeoForge nao vao ser carregados nesta sessao: {}", var2.getMessage());
         NeoBridge.LOG.debug("Detalhe", var2);
      } catch (Throwable var2) {
         NeoBridge.LOG.error("Falha ao preparar mods NeoForge; eles nao serao carregados", var2);
      }

      try {
         dev.neobridge.runtime.MixinAudit.runIfAsked();
      } catch (ReflectiveOperationException e) {
         NeoBridge.LOG.error("A autoverificacao dos mixins nao correu", e);
      }
   }
}
