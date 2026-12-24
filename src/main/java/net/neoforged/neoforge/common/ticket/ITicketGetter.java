package net.neoforged.neoforge.common.ticket;

public interface ITicketGetter<T> extends net.neoforged.neoforge.common.ticket.ITicketManager<T> {
   public abstract java.util.Collection<net.neoforged.neoforge.common.ticket.SimpleTicket<T>> getTickets();
}
