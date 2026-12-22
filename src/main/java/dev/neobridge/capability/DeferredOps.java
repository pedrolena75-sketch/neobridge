package dev.neobridge.capability;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

/**
 * Handlers do NeoForge so conhecem "simular" e "executar"; a Transfer API do Fabric usa transacoes que podem ser
 * desfeitas. A operacao e simulada na hora e executada quando a transacao mais externa e confirmada.
 *
 * <p>Como a simulacao nao ve operacoes ainda pendentes, cada slot/tanque de um mesmo inventario so aceita uma
 * operacao por transacao externa. E conservador, mas impede prometer o mesmo item duas vezes (duplicacao),
 * mesmo que o cano Fabric procure o inventario varias vezes.
 */
final class DeferredOps {
   private static final ThreadLocal<Map<TransactionContext, Set<List<Object>>>> CLAIMS = ThreadLocal.withInitial(IdentityHashMap::new);

   private DeferredOps() {
   }

   /**
    * @param owner identifica o inventario (ex.: nivel + posicao do bloco), estavel entre procuras
    * @return false se o slot ja foi usado nesta transacao externa
    */
   static boolean claim(TransactionContext tx, Object owner, int slot) {
      TransactionContext outer = tx.getOpenTransaction(0);
      Map<TransactionContext, Set<List<Object>>> claims = CLAIMS.get();
      Set<List<Object>> set = claims.get(outer);
      if (set == null) {
         set = new HashSet<>();
         claims.put(outer, set);
         outer.addOuterCloseCallback(result -> CLAIMS.get().remove(outer));
      }

      List<Object> key = List.of(owner, slot);
      if (!set.add(key)) {
         return false;
      }

      // operacao de teste abortada (o StorageUtil.move do Fabric simula antes de mover): o slot fica livre
      Set<List<Object>> claimed = set;
      tx.addCloseCallback((transaction, result) -> {
         if (result.wasAborted()) {
            claimed.remove(key);
         }
      });
      return true;
   }

   static void onCommit(TransactionContext tx, Runnable action) {
      tx.addCloseCallback(new TransactionContext.CloseCallback() {
         @Override
         public void onClose(TransactionContext transaction, TransactionContext.Result result) {
            if (!result.wasCommitted()) {
               return;
            }

            if (transaction.nestingDepth() > 0) {
               // confirmada uma aninhada: so vale se a de fora tambem for confirmada
               transaction.getOpenTransaction(transaction.nestingDepth() - 1).addCloseCallback(this);
            } else {
               // uma excecao aqui partiria o gestor de transacoes do Fabric para todos os mods
               try {
                  action.run();
               } catch (RuntimeException e) {
                  dev.neobridge.NeoBridge.LOG.error("Transferencia para um inventario/tanque NeoForge falhou ao executar", e);
               }
            }
         }
      });
   }
}
