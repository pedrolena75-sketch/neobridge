package net.neoforged.neoforge.common.util;

public class TablePrinter<T> {
   private java.util.List<net.neoforged.neoforge.common.util.TablePrinter.Header<T>> headers;
   private java.util.List<T> rows;
   public TablePrinter() {
      this.headers = null;
      this.rows = null;
   }
   public net.neoforged.neoforge.common.util.TablePrinter<T> header(java.lang.String p0, java.util.function.Function<T, java.lang.String> p1) {
      return null;
   }
   public net.neoforged.neoforge.common.util.TablePrinter<T> header(java.lang.String p0, java.util.function.Function<T, java.lang.String> p1, boolean p2) {
      return null;
   }
   public void clearRows() {
   }
   public net.neoforged.neoforge.common.util.TablePrinter<T> add(T p0) {
      return null;
   }
   public net.neoforged.neoforge.common.util.TablePrinter<T> add(T p0, T... p1) {
      return null;
   }
   public net.neoforged.neoforge.common.util.TablePrinter<T> add(java.util.Collection<? extends T> p0) {
      return null;
   }
   public java.lang.String toString() {
      return null;
   }
   public void build(java.lang.StringBuilder p0) {
   }
   private static void line(java.lang.StringBuilder p0, int p1) {
   }
   private static void pad(java.lang.StringBuilder p0, int p1) {
   }

   static class Header<T> {
      private java.lang.String name;
      private java.util.function.Function<T, java.lang.String> supplier;
      private boolean right;
      private Header(java.lang.String p0, java.util.function.Function<T, java.lang.String> p1, boolean p2) {
         this.name = p0;
         this.supplier = p1;
         this.right = p2;
      }
   }
}
