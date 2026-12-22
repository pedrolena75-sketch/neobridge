package net.neoforged.neoforge.network;

/** Os sentidos que o Forge distingue. Aqui so servem para responder a quem pergunta: a rede do Fabric ja sabe o seu. */
public enum NetworkDirection {
   PLAY_TO_SERVER,
   PLAY_TO_CLIENT,
   LOGIN_TO_SERVER,
   LOGIN_TO_CLIENT,
   CONFIGURATION_TO_SERVER,
   CONFIGURATION_TO_CLIENT;

   public boolean isServerbound() {
      return this == PLAY_TO_SERVER || this == LOGIN_TO_SERVER || this == CONFIGURATION_TO_SERVER;
   }

   public boolean isClientbound() {
      return !this.isServerbound();
   }
}
