package net.neoforged.neoforge.common.ticket;

public class ChunkTicketManager<T> implements net.neoforged.neoforge.common.ticket.ITicketGetter<T> {
   private java.util.Set<net.neoforged.neoforge.common.ticket.SimpleTicket<T>> tickets;
   public net.minecraft.world.level.ChunkPos pos;
   public ChunkTicketManager(net.minecraft.world.level.ChunkPos p0) {
      this.tickets = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
      this.pos = p0;
   }
   public void add(net.neoforged.neoforge.common.ticket.SimpleTicket<T> p0) {
      this.tickets.add(p0);
   }
   public void remove(net.neoforged.neoforge.common.ticket.SimpleTicket<T> p0) {
      this.tickets.remove(p0);
   }
   public java.util.Collection<net.neoforged.neoforge.common.ticket.SimpleTicket<T>> getTickets() {
      return this.tickets;
   }
}
