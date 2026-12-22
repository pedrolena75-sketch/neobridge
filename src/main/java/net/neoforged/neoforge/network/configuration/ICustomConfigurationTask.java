package net.neoforged.neoforge.network.configuration;

import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ConfigurationTask;

/**
 * Uma tarefa que corre entre o jogador entrar e o mundo aparecer, antes do jogo comecar: e por aqui que mods como o
 * Mekanism e o CodeChickenLib mandam ao cliente o que ele precisa de saber de antemao.
 */
public interface ICustomConfigurationTask extends ConfigurationTask {
   void run(Consumer<CustomPacketPayload> sender);

   @Override
   default void start(Consumer<Packet<?>> sender) {
      this.run(payload -> sender.accept(new ClientboundCustomPayloadPacket(payload)));
   }
}
