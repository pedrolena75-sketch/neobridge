package net.neoforged.neoforge.common.util;

public final class LogMessageAdapter implements org.apache.logging.log4j.message.Message,org.apache.logging.log4j.util.StringBuilderFormattable {
   private java.util.function.Consumer<java.lang.StringBuilder> builder;
   private static final java.lang.Object[] EMPTY = null;
   public LogMessageAdapter(java.util.function.Consumer<java.lang.StringBuilder> p0) {
      this.builder = p0;
   }
   public java.lang.String getFormattedMessage() {
      return null;
   }
   public java.lang.String getFormat() {
      return null;
   }
   public java.lang.Object[] getParameters() {
      return null;
   }
   public java.lang.Throwable getThrowable() {
      return null;
   }
   public void formatTo(java.lang.StringBuilder p0) {
   }
   public static org.apache.logging.log4j.message.Message adapt(java.util.function.Consumer<java.lang.StringBuilder> p0) {
      return null;
   }
   public final java.lang.String toString() {
      return null;
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.function.Consumer<java.lang.StringBuilder> builder() {
      return null;
   }
}
