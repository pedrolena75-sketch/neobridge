package dev.neobridge.bridge;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForgeConfig;

/** advertiseDedicatedServerToLan: um servidor dedicado aparece sozinho na lista de quem esta na mesma rede. */
final class LanAnnouncer {
   private static Thread thread;

   private LanAnnouncer() {
   }

   static void start(MinecraftServer server) {
      if (!server.isDedicatedServer() || !NeoForgeConfig.SERVER.advertiseDedicatedServerToLan.get()) {
         return;
      }

      byte[] message = ("[MOTD]" + server.getMotd() + "[/MOTD][AD]" + server.getPort() + "[/AD]").getBytes(StandardCharsets.UTF_8);
      thread = new Thread(() -> {
         try (DatagramSocket socket = new DatagramSocket()) {
            // o endereco onde o jogo procura mundos abertos na rede (LanServerDetection)
            DatagramPacket packet = new DatagramPacket(message, message.length, InetAddress.getByName("224.0.2.60"), 4445);
            while (true) {
               socket.send(packet);
               Thread.sleep(1500L);
            }
         } catch (IOException e) {
            NeoBridge.LOG.warn("Nao consegui anunciar o servidor na rede local: {}", e.toString());
         } catch (InterruptedException e) {
            // o servidor parou
         }
      }, "NeoBridge LAN announcer");
      thread.setDaemon(true);
      thread.start();
   }

   static void stop() {
      if (thread != null) {
         thread.interrupt();
         thread = null;
      }
   }
}
