package net.neoforged.neoforge.event;

import java.lang.reflect.Method;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

// Testes de jogo (GameTest) dos mods NeoForge nao sao registados pelo NeoBridge.
public class RegisterGameTestsEvent extends Event implements IModBusEvent {
   public void register(Method testMethod) {
   }

   public void register(Class<?> testClass) {
   }
}
