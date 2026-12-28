package net.neoforged.neoforge.common.ticket;

public abstract class SimpleTicket<T> {
   private net.neoforged.neoforge.common.ticket.ITicketManager<T> masterManager;
   private net.neoforged.neoforge.common.ticket.ITicketManager<T>[] dummyManagers;
   protected boolean isValid;
   public SimpleTicket() {
   }
   public final void setManager(net.neoforged.neoforge.common.ticket.ITicketManager<T> p0, net.neoforged.neoforge.common.ticket.ITicketManager<T>... p1) {
      com.google.common.base.Preconditions.checkState(this.masterManager == null, "O ticket ja tem gestor");
      this.masterManager = p0;
      this.dummyManagers = p1;
   }
   public boolean isValid() {
      return this.isValid;
   }
   public void invalidate() {
      if (this.isValid) {
         this.forEachManager(manager -> manager.remove(this));
      }
      this.isValid = false;
   }
   public boolean unload(net.neoforged.neoforge.common.ticket.ITicketManager<T> p0) {
      if (p0 != this.masterManager) {
         return false;
      }
      // o chunk principal foi-se: tira o ticket dos outros, que so o tinham emprestado
      for (net.neoforged.neoforge.common.ticket.ITicketManager<T> dummy : this.dummyManagers) {
         dummy.remove(this);
      }
      this.isValid = false;
      return true;
   }
   public void validate() {
      if (!this.isValid) {
         this.forEachManager(manager -> manager.add(this));
      }
      this.isValid = true;
   }
   public abstract boolean matches(T p0);
   protected final void forEachManager(java.util.function.Consumer<net.neoforged.neoforge.common.ticket.ITicketManager<T>> p0) {
      p0.accept(this.masterManager);
      for (net.neoforged.neoforge.common.ticket.ITicketManager<T> dummy : this.dummyManagers) {
         p0.accept(dummy);
      }
   }
   protected final net.neoforged.neoforge.common.ticket.ITicketManager<T> getMasterManager() {
      return this.masterManager;
   }
   protected final net.neoforged.neoforge.common.ticket.ITicketManager<T>[] getDummyManagers() {
      return this.dummyManagers;
   }
}
