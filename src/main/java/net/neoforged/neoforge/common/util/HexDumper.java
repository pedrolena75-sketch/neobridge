package net.neoforged.neoforge.common.util;

public class HexDumper {
   public HexDumper() {
   }
   public static java.lang.String dump(io.netty.buffer.ByteBuf p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, HexDumper.class, "net/neoforged/neoforge/common/util/HexDumper", "dump");
   }
   public static java.lang.String dump(byte[] p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, HexDumper.class, "net/neoforged/neoforge/common/util/HexDumper", "dump");
   }
   public static java.lang.String dump(byte[] p0, int p1) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, HexDumper.class, "net/neoforged/neoforge/common/util/HexDumper", "dump");
   }

   static class Instance {
      private static final java.lang.String HEX = null;
      private int marked;
      private java.lang.StringBuilder buf;
      private char[] ascii;
      private int index;
      private Instance(int p0, int p1) {
         this.marked = p0;
         this.buf = null;
      }
      public void add(byte p0) {
      }
      public java.lang.String finish() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, HexDumper.Instance.class, "net/neoforged/neoforge/common/util/HexDumper$Instance", "finish");
      }
   }
}
