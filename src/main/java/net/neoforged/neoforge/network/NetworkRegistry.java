/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network;

import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/**
 * A porta de entrada da geracao antiga da rede do Forge — a que a documentacao do Forge 1.21.1 ainda mostra. As versoes
 * de protocolo sao aceites e postas de lado: aqui o canal existe sempre, e quem nao o conhecer descarta o pacote.
 *
 * <p>Nao confundir com o {@code net.neoforged.neoforge.network.registration.NetworkRegistry} do NeoForge, que vive
 * noutro pacote e e outra coisa.
 */
public final class NetworkRegistry {
   /** Os valores que o Forge usa para dizer "deste lado nao ha nada" e "aceito um lado sem mods". */
   public static final String ABSENT = "ABSENT \u0001";
   public static final String ACCEPTVANILLA = "ALLOWVANILLA \u0001";

   private NetworkRegistry() {
   }

   public static SimpleChannel newSimpleChannel(
      ResourceLocation name, Supplier<String> networkProtocolVersion, Predicate<String> clientAcceptedVersions, Predicate<String> serverAcceptedVersions
   ) {
      return new SimpleChannel(name);
   }

   public static EventNetworkChannel newEventChannel(
      ResourceLocation name, Supplier<String> networkProtocolVersion, Predicate<String> clientAcceptedVersions, Predicate<String> serverAcceptedVersions
   ) {
      return new EventNetworkChannel(name);
   }
}
