/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.bus.api;

public abstract class Event {
   boolean isCanceled;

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

   // ---- o que o Event do Forge tem a mais. Os nomes levam prefixo porque varios eventos do NeoForge tem um
   // getResult()/setResult() seu, com outro tipo; o ForgeJars troca as chamadas dos mods Forge para estes ----

   private Event.Result neobridge$result = Event.Result.DEFAULT;

   public final Event.Result neobridge$getResult() {
      return this.neobridge$result;
   }

   /**
    * No NeoForge cada evento tem o seu tipo de resultado, mas todos com tres valores pela mesma ordem (sim, normal,
    * nao): passa-se pela posicao. Os que so se cancelam ficam cancelados com o DENY.
    */
   public final void neobridge$setResult(Event.Result result) {
      this.neobridge$result = result;
      for (java.lang.reflect.Method method : this.getClass().getMethods()) {
         if (method.getName().equals("setResult") && method.getParameterCount() == 1 && method.getParameterTypes()[0].isEnum()) {
            Object[] values = method.getParameterTypes()[0].getEnumConstants();
            if (values.length == 3) {
               try {
                  method.invoke(this, values[result == Event.Result.ALLOW ? 0 : result == Event.Result.DEFAULT ? 1 : 2]);
               } catch (ReflectiveOperationException e) {
                  throw new IllegalStateException(e);
               }

               return;
            }
         }
      }

      if (this instanceof ICancellableEvent && result != Event.Result.DEFAULT) {
         this.setCanceled(result == Event.Result.DENY);
      }
   }

   public boolean isCancelable() {
      return this instanceof ICancellableEvent;
   }

   /** No Forge marca os eventos com resultado; aqui todos o tem. */
   @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
   public @interface HasResult {
   }

   public enum Result {
      DENY,
      DEFAULT,
      ALLOW;

      public boolean isDefault() {
         return this == DEFAULT;
      }

      public boolean isDenied() {
         return this == DENY;
      }

      public boolean isAllowed() {
         return this == ALLOW;
      }
   }
}
