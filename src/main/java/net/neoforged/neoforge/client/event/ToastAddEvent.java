package net.neoforged.neoforge.client.event;

public class ToastAddEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.client.gui.components.toasts.Toast toast;
   public ToastAddEvent(net.minecraft.client.gui.components.toasts.Toast p0) {
      this.toast = p0;
   }
   public net.minecraft.client.gui.components.toasts.Toast getToast() {
      return this.toast;
   }
}
