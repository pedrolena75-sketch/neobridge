package net.neoforged.bus.api;

public abstract class Event {
   boolean isCanceled;
   /** A resposta de um mod Forge a este evento (ver ForgeCalls). */
   public Result neobridge$result = Result.DEFAULT;

   protected Event() {
   }

   /**
    * No Forge estes dois metodos estao nesta classe; no NeoForge passaram para a interface ICancellableEvent. Ficam nos
    * dois sitios, sobre o mesmo campo, para os mods Forge que chamam setCanceled num evento do tipo base.
    */
   public boolean isCanceled() {
      return this.isCanceled;
   }

   public void setCanceled(boolean canceled) {
      this.isCanceled = canceled;
   }

   /** Do Forge: o mod deixa, recusa, ou nao tem opiniao. */
   public enum Result {
      DENY,
      DEFAULT,
      ALLOW
   }
}
