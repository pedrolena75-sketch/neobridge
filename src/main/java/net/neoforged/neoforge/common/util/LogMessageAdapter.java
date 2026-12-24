package net.neoforged.neoforge.common.util;

public final class LogMessageAdapter implements org.apache.logging.log4j.message.Message,org.apache.logging.log4j.util.StringBuilderFormattable {
   private java.util.function.Consumer<java.lang.StringBuilder> builder;
   private static final java.lang.Object[] EMPTY = null;
   public LogMessageAdapter(java.util.function.Consumer<java.lang.StringBuilder> p0) {
      this.builder = p0;
   }
   public java.lang.String getFormattedMessage() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, LogMessageAdapter.class, "net/neoforged/neoforge/common/util/LogMessageAdapter", "getFormattedMessage");
   }
   public java.lang.String getFormat() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, LogMessageAdapter.class, "net/neoforged/neoforge/common/util/LogMessageAdapter", "getFormat");
   }
   public java.lang.Object[] getParameters() {
      return (java.lang.Object[])dev.neobridge.runtime.LateLink.stub(java.lang.Object[].class, this, LogMessageAdapter.class, "net/neoforged/neoforge/common/util/LogMessageAdapter", "getParameters");
   }
   public java.lang.Throwable getThrowable() {
      return (java.lang.Throwable)dev.neobridge.runtime.LateLink.stub(java.lang.Throwable.class, this, LogMessageAdapter.class, "net/neoforged/neoforge/common/util/LogMessageAdapter", "getThrowable");
   }
   public void formatTo(java.lang.StringBuilder p0) {
   }
   public static org.apache.logging.log4j.message.Message adapt(java.util.function.Consumer<java.lang.StringBuilder> p0) {
      return (org.apache.logging.log4j.message.Message)dev.neobridge.runtime.LateLink.stub(org.apache.logging.log4j.message.Message.class, null, LogMessageAdapter.class, "net/neoforged/neoforge/common/util/LogMessageAdapter", "adapt");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, LogMessageAdapter.class, "net/neoforged/neoforge/common/util/LogMessageAdapter", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.function.Consumer<java.lang.StringBuilder> builder() {
      return (java.util.function.Consumer<java.lang.StringBuilder>)dev.neobridge.runtime.LateLink.stub(java.util.function.Consumer.class, this, LogMessageAdapter.class, "net/neoforged/neoforge/common/util/LogMessageAdapter", "builder");
   }
}
