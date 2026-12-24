package net.neoforged.neoforge.common.ticket;

public abstract class SimpleTicket<T> {
   private net.neoforged.neoforge.common.ticket.ITicketManager<T> masterManager;
   private net.neoforged.neoforge.common.ticket.ITicketManager<T>[] dummyManagers;
   protected boolean isValid;
   public SimpleTicket() {
   }
   public final void setManager(net.neoforged.neoforge.common.ticket.ITicketManager<T> p0, net.neoforged.neoforge.common.ticket.ITicketManager<T>... p1) {
   }
   public boolean isValid() {
      return false;
   }
   public void invalidate() {
   }
   public boolean unload(net.neoforged.neoforge.common.ticket.ITicketManager<T> p0) {
      return false;
   }
   public void validate() {
   }
   public abstract boolean matches(T p0);
   protected final void forEachManager(java.util.function.Consumer<net.neoforged.neoforge.common.ticket.ITicketManager<T>> p0) {
   }
   protected final net.neoforged.neoforge.common.ticket.ITicketManager<T> getMasterManager() {
      return this.masterManager;
   }
   protected final net.neoforged.neoforge.common.ticket.ITicketManager<T>[] getDummyManagers() {
      return this.dummyManagers;
   }
}
