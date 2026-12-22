package net.neoforged.fml.event.lifecycle;

import java.util.function.Predicate;
import java.util.stream.Stream;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;

public class InterModProcessEvent extends ParallelDispatchEvent {
   public InterModProcessEvent(ModContainer container) {
      super(container);
   }

   public Stream<InterModComms.IMCMessage> getIMCStream() {
      return InterModComms.getMessages(this.getContainer().getModId());
   }

   public Stream<InterModComms.IMCMessage> getIMCStream(Predicate<String> methodFilter) {
      return InterModComms.getMessages(this.getContainer().getModId(), methodFilter);
   }
}
