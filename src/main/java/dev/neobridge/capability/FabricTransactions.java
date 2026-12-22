package dev.neobridge.capability;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

final class FabricTransactions {
   private FabricTransactions() {
   }

   // Abre uma transacao aninhada se ja houver uma aberta nesta thread (ex.: chamado de dentro de um cano Fabric).
   static Transaction open() {
      TransactionContext current = Transaction.getCurrentUnsafe();
      return current == null ? Transaction.openOuter() : current.openNested();
   }
}
