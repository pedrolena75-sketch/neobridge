package dev.neobridge.event;

import dev.neobridge.NeoBridge;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;

public class BridgeEventBus implements IEventBus {
   private static final BridgeEventBus.Listener[] NONE = new BridgeEventBus.Listener[0];
   /**
    * Eventos em que a excecao de um listener so desliga esse listener (fica no log) em vez de interromper o evento:
    * os que correm dentro do carregamento de recursos, onde uma falha deixava o jogo parado no ecra da Mojang.
    */
   public static final Set<Class<?>> TOLERANT = ConcurrentHashMap.newKeySet();
   private final String name;
   private final List<BridgeEventBus.Listener> listeners = new ArrayList<>();
   private final Map<Class<?>, BridgeEventBus.Listener[]> cache = new ConcurrentHashMap<>();

   /** So nos buses criados com BusBuilder.startShutdown(): ate ao start() nao entregam nada. */
   private volatile boolean stopped;

   public BridgeEventBus(String name) {
      this(name, false);
   }

   protected BridgeEventBus(String name, boolean stopped) {
      this.name = name;
      this.stopped = stopped;
   }

   private synchronized void add(EventPriority priority, boolean receiveCanceled, Class<?> type, Consumer<?> consumer, Object owner) {
      this.listeners.add(new BridgeEventBus.Listener(priority, receiveCanceled, type, (Consumer<Event>)consumer, owner, neobridge$activeMod()));
      this.listeners.sort(Comparator.comparingInt(l -> l.priority.ordinal()));
      this.cache.clear();
   }

   private BridgeEventBus.Listener[] listenersFor(Class<?> eventClass) {
      BridgeEventBus.Listener[] cached = this.cache.get(eventClass);
      if (cached != null) {
         return cached;
      } else {
         synchronized (this) {
            List<BridgeEventBus.Listener> matching = new ArrayList<>();

            for (BridgeEventBus.Listener l : this.listeners) {
               if (l.accepts(eventClass)) {
                  matching.add(l);
               }
            }

            BridgeEventBus.Listener[] result = matching.isEmpty() ? NONE : matching.toArray(BridgeEventBus.Listener[]::new);
            this.cache.put(eventClass, result);
            return result;
         }
      }
   }

   /** Ha alguem a ouvir este evento no bus do jogo? (para os mixins nao criarem eventos a toa) */
   public static boolean heard(Class<? extends Event> eventClass) {
      return ((BridgeEventBus)net.neoforged.neoforge.common.NeoForge.EVENT_BUS).hasListeners(eventClass);
   }

   public boolean hasListeners(Class<? extends Event> eventClass) {
      return this.listenersFor(eventClass).length > 0;
   }

   @Override
   public void register(Object target) {
      this.register(target, type -> true, true);
   }

   /**
    * So os metodos cujo tipo de evento passa no filtro (ex.: @EventBusSubscriber sem bus, repartido entre o bus do
    * mod e o do jogo conforme o evento e IModBusEvent).
    */
   public void register(Object target, java.util.function.Predicate<Class<?>> eventFilter, boolean requireAny) {
      // como nos buses do Forge e do NeoForge: o mesmo objeto registado outra vez nao conta (o Balm regista a dobrar)
      synchronized (this) {
         if (this.listeners.stream().anyMatch(l -> l.owner == target)) {
            return;
         }
      }

      boolean isStatic = target instanceof Class;
      Class<?> cls = isStatic ? (Class)target : target.getClass();
      boolean found = false;
      Set<String> seen = new java.util.HashSet<>();

      // o bus do Forge e o do NeoForge percorrem a hierarquia toda: um handler herdado de uma classe base tambem conta
      for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
         for (Method m : c.getDeclaredMethods()) {
            SubscribeEvent ann = m.getAnnotation(SubscribeEvent.class);
            if (ann != null && Modifier.isStatic(m.getModifiers()) == isStatic) {
               if (m.getParameterCount() != 1 || !Event.class.isAssignableFrom(m.getParameterTypes()[0])) {
                  throw new IllegalArgumentException("@SubscribeEvent invalido em " + m + ": precisa de 1 parametro do tipo Event");
               }

               if (!eventFilter.test(m.getParameterTypes()[0])) {
                  continue;
               }

               // vem-se de baixo para cima: o metodo redefinido numa subclasse ja foi apanhado, o da base e o mesmo
               if (!seen.add(m.getName() + '(' + m.getParameterTypes()[0].getName() + ')')) {
                  continue;
               }

               m.setAccessible(true);
               Object receiver = isStatic ? null : target;
               this.add(ann.priority(), ann.receiveCanceled(), m.getParameterTypes()[0], handler(m, receiver), target);
               found = true;
            }
         }
      }

      if (!found && requireAny) {
         // o bus do Forge aceita calado um objeto sem handlers; rebentar aqui desligava o mod inteiro por nada
         NeoBridge.LOG.warn("{} nao tem metodos @SubscribeEvent {}: nao ha nada para registar", cls.getName(), isStatic ? "estaticos" : "de instancia");
      }
   }

   /**
    * O metodo @SubscribeEvent como Consumer, por um MethodHandle preparado aqui: o Method.invoke criava um array em cada
    * evento (ticks, desenho) e era mais lento. Se o MethodHandle nao se puder criar, fica o Method.invoke.
    */
   private static Consumer<Event> handler(Method m, Object receiver) {
      Consumer<Event> all = plainHandler(m, receiver);
      // metodo(AttachCapabilitiesEvent<BlockEntity>): no Forge so recebe os eventos desse tipo
      if (net.neoforged.bus.api.IGenericEvent.class.isAssignableFrom(m.getParameterTypes()[0])
         && m.getGenericParameterTypes()[0] instanceof java.lang.reflect.ParameterizedType wanted && wanted.getActualTypeArguments().length == 1) {
         java.lang.reflect.Type arg = wanted.getActualTypeArguments()[0];
         java.lang.reflect.Type filter = arg instanceof java.lang.reflect.ParameterizedType inner ? inner.getRawType() : arg;
         if (filter instanceof Class<?>) {
            return e -> {
               if (((net.neoforged.bus.api.IGenericEvent<?>)e).getGenericType() == filter) {
                  all.accept(e);
               }
            };
         }
      }

      return all;
   }

   private static Consumer<Event> plainHandler(Method m, Object receiver) {
      try {
         MethodHandle h = MethodHandles.lookup().unreflect(m);
         MethodHandle exact = (receiver == null ? h : h.bindTo(receiver)).asType(MethodType.methodType(void.class, Event.class));
         return e -> {
            try {
               exact.invokeExact(e);
            } catch (RuntimeException | Error x) {
               throw x;
            } catch (Throwable t) {
               throw sneaky(t);
            }
         };
      } catch (IllegalAccessException | RuntimeException e) {
         return e2 -> invoke(m, receiver, e2);
      }
   }

   private static void invoke(Method m, Object receiver, Event e) {
      try {
         m.invoke(receiver, e);
      } catch (InvocationTargetException var4) {
         throw sneaky(var4.getCause());
      } catch (IllegalAccessException var5) {
         throw new IllegalStateException(var5);
      }
   }

   private static <X extends Throwable> RuntimeException sneaky(Throwable t) throws X {
      throw (X)t;
   }

   @Override
   public <T extends Event> void addListener(Consumer<T> consumer) {
      this.add(EventPriority.NORMAL, false, null, consumer, consumer);
   }

   @Override
   public <T extends Event> void addListener(Class<T> eventType, Consumer<T> consumer) {
      this.add(EventPriority.NORMAL, false, eventType, consumer, consumer);
   }

   @Override
   public <T extends Event> void addListener(EventPriority priority, Consumer<T> consumer) {
      this.add(priority, false, null, consumer, consumer);
   }

   @Override
   public <T extends Event> void addListener(EventPriority priority, Class<T> eventType, Consumer<T> consumer) {
      this.add(priority, false, eventType, consumer, consumer);
   }

   @Override
   public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Consumer<T> consumer) {
      this.add(priority, receiveCanceled, null, consumer, consumer);
   }

   @Override
   public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> eventType, Consumer<T> consumer) {
      this.add(priority, receiveCanceled, eventType, consumer, consumer);
   }

   @Override
   public <T extends Event> void addListener(boolean receiveCanceled, Consumer<T> consumer) {
      this.add(EventPriority.NORMAL, receiveCanceled, null, consumer, consumer);
   }

   @Override
   public <T extends Event> void addListener(boolean receiveCanceled, Class<T> eventType, Consumer<T> consumer) {
      this.add(EventPriority.NORMAL, receiveCanceled, eventType, consumer, consumer);
   }

   /** Qual o mod a ser carregado neste momento, se e que ha algum. */
   private static String neobridge$activeMod() {
      try {
         net.neoforged.fml.ModContainer container = net.neoforged.fml.ModLoadingContext.get().neobridge$active();
         return container == null ? null : container.getModId();
      } catch (Throwable ignored) {
         // registar um listener nunca pode falhar por causa disto
         return null;
      }
   }

   /**
    * Tira do bus tudo o que um mod registou. Um mod que rebenta e desativado, mas os @SubscribeEvent dele ficavam no
    * bus: continuavam a correr a cada evento e a rebentar outra vez, muitas vezes levando o jogo todo atras.
    */
   public synchronized int neobridge$unregisterMod(String modId) {
      int before = this.listeners.size();
      if (this.listeners.removeIf(l -> modId.equals(l.mod))) {
         this.cache.clear();
      }

      return before - this.listeners.size();
   }

   @Override
   public synchronized void unregister(Object object) {
      if (this.listeners.removeIf(l -> l.owner == object)) {
         this.cache.clear();
      }
   }

   @Override
   public <T extends Event> T post(T event) {
      return this.dispatch(null, event);
   }

   @Override
   public <T extends Event> T post(EventPriority phase, T event) {
      return this.dispatch(phase, event);
   }

   protected <T extends Event> T dispatch(EventPriority phase, T event) {
      Class<?> eventClass = event.getClass();
      BridgeEventBus.Listener[] targets = this.listenersFor(eventClass);
      if (targets.length == 0 || this.stopped) {
         return event;
      } else {
         ICancellableEvent cancellable = event instanceof ICancellableEvent c ? c : null;

         for (BridgeEventBus.Listener l : targets) {
            if (l.broken) {
               continue;
            }

            try {
               this.invoke(l, phase, event, eventClass, cancellable);
            } catch (RuntimeException e) {
               if (!TOLERANT.contains(eventClass)) {
                  throw e;
               }

               Object owner = l.owner instanceof Class<?> c ? c.getName() : (l.owner != null ? l.owner.getClass().getName() : this.name);
               NeoBridge.LOG.error("Listener de {} em {} falhou; o resto continua", eventClass.getSimpleName(), owner, e);
            } catch (LinkageError e) {
               // listener de um mod com classes em falta (ou desativado): desligar so este listener
               l.broken = true;
               Object owner = l.owner instanceof Class<?> c ? c.getName() : (l.owner != null ? l.owner.getClass().getName() : this.name);
               String missing = e instanceof NoClassDefFoundError ? dev.neobridge.loader.RuntimeNames.readable(String.valueOf(e.getMessage()).replace('/', '.')) : null;
               if (missing != null && !missing.startsWith("net.minecraft.") && !missing.startsWith("net.neoforged.")) {
                  NeoBridge.LOG.warn(
                     "Listener de {} em {} desligado: precisa de {}, de outro mod que nao esta instalado (o resto do mod continua)",
                     eventClass.getSimpleName(), owner, missing
                  );
                  String modId = dev.neobridge.NeoModManager.isNeoForgeMod(this.name)
                     ? this.name
                     : dev.neobridge.NeoModManager.modIdOf(l.owner instanceof Class<?> c ? c : (l.owner != null ? l.owner.getClass() : null));
                  dev.neobridge.NeoModManager.noteMissingClass(modId, missing);
               } else {
                  NeoBridge.LOG.error("Listener de {} em {} desligado: {}", eventClass.getSimpleName(), owner, dev.neobridge.loader.RuntimeNames.readable(e.toString()), e);
               }
            }
         }

         return event;
      }
   }

   private void invoke(BridgeEventBus.Listener l, EventPriority phase, Event event, Class<?> eventClass, ICancellableEvent cancellable) {
      if ((phase == null || l.priority == phase) && (cancellable == null || l.receiveCanceled || !cancellable.isCanceled())) {
         if (l.type != null) {
            l.consumer.accept(event);
         } else if (!l.mismatched.contains(eventClass)) {
            try {
               l.consumer.accept(event);
            } catch (ClassCastException var11) {
               if (!isListenerTypeMismatch(var11)) {
                  throw var11;
               }

               l.mismatched.add(eventClass);
               this.cache.remove(eventClass);
            }
         }
      }
   }

   /**
    * O ClassCastException veio do proprio despacho (o listener e de outro tipo de evento) e nao de dentro do listener?
    * Sem rasto nao da para saber: a JVM tira mensagem e rasto as excecoes que se repetem em codigo ja compilado
    * (OmitStackTraceInFastThrow, ligado por omissao), e as que se repetem sao estas do despacho. Antes contavam como
    * erro do mod, que era desativado ao acaso (o Create e o AE2 com o GuideME instalado, "ClassCastException: null").
    */
   private static boolean isListenerTypeMismatch(ClassCastException e) {
      StackTraceElement[] st = e.getStackTrace();
      if (st.length == 0) {
         return true;
      } else {
         String self = BridgeEventBus.class.getName();
         return st[0].getClassName().equals(self) ? true : st.length > 1 && st[1].getClassName().equals(self) && st[0].getMethodName().equals("accept");
      }
   }

   @Override
   public void start() {
      this.stopped = false;
   }

   @Override
   public String toString() {
      return "BridgeEventBus[" + this.name + "]";
   }

   private static final class Listener {
      final EventPriority priority;
      final boolean receiveCanceled;
      final Class<?> type;
      final Consumer<Event> consumer;
      final Object owner;
      /** O mod que registou este listener, para o poder tirar se o mod for desativado (null: nao veio de um mod). */
      final String mod;
      final Set<Class<?>> mismatched;
      volatile boolean broken;

      Listener(EventPriority priority, boolean receiveCanceled, Class<?> type, Consumer<Event> consumer, Object owner, String mod) {
         this.priority = priority;
         this.receiveCanceled = receiveCanceled;
         this.type = type;
         this.consumer = consumer;
         this.owner = owner;
         this.mod = mod;
         this.mismatched = type == null ? ConcurrentHashMap.<Class<?>>newKeySet() : Set.<Class<?>>of();
      }

      boolean accepts(Class<?> eventClass) {
         return this.type != null ? this.type.isAssignableFrom(eventClass) : !this.mismatched.contains(eventClass);
      }
   }
}
