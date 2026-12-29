package dev.neobridge.runtime;

import dev.neobridge.NeoBridge;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;

/**
 * Autoverificacao: com -Dneobridge.audit=true carrega todas as classes visadas pelos mixins, diz quais falham e sai antes
 * de o jogo abrir. Compilar nao chega: um alvo que mudou de assinatura so rebenta quando a classe e carregada.
 */
public final class MixinAudit {
   private MixinAudit() {
   }

   public static void runIfAsked() throws ReflectiveOperationException {
      if (!Boolean.getBoolean("neobridge.audit")) {
         return;
      }

      Set<String> targets = new TreeSet<>();
      // os configs ja escolhidos so estao nos campos privados do transformador
      Object processor = field(MixinEnvironment.getCurrentEnvironment().getActiveTransformer(), "processor");
      for (Object config : (List<?>)field(processor, "configs")) {
         targets.addAll(((IMixinConfig)config).getTargets());
      }

      int failed = 0;
      for (String target : targets) {
         try {
            Class.forName(target, false, MixinAudit.class.getClassLoader());
         } catch (Throwable t) {
            failed++;
            Throwable root = t;
            while (root.getCause() != null && root.getCause() != root) {
               root = root.getCause();
            }

            NeoBridge.LOG.error("AUDIT {} -> {}", target, root.toString());
            for (Throwable detail : root.getSuppressed()) { // o MixinExtras diz aqui que variavel local nao encontrou
               NeoBridge.LOG.error("AUDIT   {} / {}", detail.getMessage(), detail.getCause());
            }
         }
      }

      NeoBridge.LOG.info("AUDIT fim: {} classes, {} falhas", targets.size(), failed);
      System.exit(failed == 0 ? 0 : 1);
   }

   private static Object field(Object owner, String name) throws ReflectiveOperationException {
      Field field = owner.getClass().getDeclaredField(name);
      field.setAccessible(true);
      return field.get(owner);
   }
}
