package net.neoforged.neoforge.client.model.obj;

public class ObjTokenizer implements java.lang.AutoCloseable {
   private java.io.BufferedReader lineReader;
   public ObjTokenizer(java.io.InputStream p0) {
      this.lineReader = null;
   }
   public java.lang.String[] readAndSplitLine(boolean p0) {
      return (java.lang.String[])dev.neobridge.runtime.LateLink.stub(java.lang.String[].class, this, ObjTokenizer.class, "net/neoforged/neoforge/client/model/obj/ObjTokenizer", "readAndSplitLine");
   }
   public void close() {
   }
}
