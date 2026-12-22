package net.neoforged.neoforge.network.event;

import java.util.LinkedList;
import java.util.Queue;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.server.network.ConfigurationTask;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/**
 * Os mods registam aqui as tarefas que querem correr quando um jogador entra. As assinaturas tem de bater certo com as
 * do NeoForge: o register recebe a ConfigurationTask da vanilla (nao a ICustomConfigurationTask) e o getListener
 * devolve o ServerConfigurationPacketListener, senao os mods apanham NoSuchMethodError.
 */
public class RegisterConfigurationTasksEvent extends Event implements IModBusEvent {
   private final Queue<ConfigurationTask> configurationTasks = new LinkedList<>();
   private final ServerConfigurationPacketListener listener;

   public RegisterConfigurationTasksEvent(ServerConfigurationPacketListener listener) {
      this.listener = listener;
   }

   public void register(ConfigurationTask task) {
      if (task != null) {
         this.configurationTasks.add(task);
      }
   }

   public Queue<ConfigurationTask> getConfigurationTasks() {
      return new LinkedList<>(this.configurationTasks);
   }

   public ServerConfigurationPacketListener getListener() {
      return this.listener;
   }
}
