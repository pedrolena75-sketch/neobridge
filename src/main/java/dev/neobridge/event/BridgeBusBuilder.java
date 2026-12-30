package dev.neobridge.event;

import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventListener;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.IEventClassChecker;
import net.neoforged.bus.api.IEventExceptionHandler;

/** As opcoes do bus que um mod cria para si. O tipo verifica-se sempre no post, e o post por fase e sempre aceite. */
public final class BridgeBusBuilder implements BusBuilder {
   private IEventExceptionHandler handler;
   private IEventClassChecker checker = eventClass -> {};
   private boolean stopped;

   @Override
   public BusBuilder setExceptionHandler(IEventExceptionHandler value) {
      this.handler = value;
      return this;
   }

   @Override
   public BusBuilder startShutdown() {
      this.stopped = true;
      return this;
   }

   @Override
   public BusBuilder checkTypesOnDispatch() {
      return this;
   }

   @Override
   public BusBuilder classChecker(IEventClassChecker value) {
      this.checker = value;
      return this;
   }

   @Override
   public BusBuilder allowPerPhasePost() {
      return this;
   }

   @Override
   public IEventBus build() {
      return new BridgeEventBus("bus de um mod", this.stopped) {
         private final IEventClassChecker checker = BridgeBusBuilder.this.checker;
         private final IEventExceptionHandler handler = BridgeBusBuilder.this.handler;

         @Override
         protected <T extends Event> T dispatch(EventPriority phase, T event) {
            this.checker.check(event.getClass());
            try {
               return super.dispatch(phase, event);
            } catch (Throwable t) {
               if (this.handler != null) {
                  // shortcut: sem a lista de listeners; so interessa a quem a mostre no log
                  this.handler.handleException(this, event, new EventListener[0], 0, t);
               }

               throw t;
            }
         }
      };
   }
}
