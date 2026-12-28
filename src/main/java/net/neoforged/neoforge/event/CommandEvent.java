package net.neoforged.neoforge.event;

public class CommandEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private com.mojang.brigadier.ParseResults<net.minecraft.commands.CommandSourceStack> parse;
   private java.lang.Throwable exception;
   public CommandEvent(com.mojang.brigadier.ParseResults<net.minecraft.commands.CommandSourceStack> p0) {
      this.parse = p0;
   }
   public com.mojang.brigadier.ParseResults<net.minecraft.commands.CommandSourceStack> getParseResults() {
      return this.parse;
   }
   public void setParseResults(com.mojang.brigadier.ParseResults<net.minecraft.commands.CommandSourceStack> p0) {
      this.parse = p0;
   }
   public java.lang.Throwable getException() {
      return this.exception;
   }
   public void setException(java.lang.Throwable p0) {
      this.exception = p0;
   }
}
