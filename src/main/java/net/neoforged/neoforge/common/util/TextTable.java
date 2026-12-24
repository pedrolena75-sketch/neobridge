package net.neoforged.neoforge.common.util;

public class TextTable {
   private java.util.List<net.neoforged.neoforge.common.util.TextTable.Column> columns;
   private java.util.List<net.neoforged.neoforge.common.util.TextTable.Row> rows;
   public TextTable(java.util.List<net.neoforged.neoforge.common.util.TextTable.Column> p0) {
      this.columns = p0;
      this.rows = null;
   }
   public static net.neoforged.neoforge.common.util.TextTable.Column column(java.lang.String p0) {
      return (net.neoforged.neoforge.common.util.TextTable.Column)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.util.TextTable.Column.class, null, TextTable.class, "net/neoforged/neoforge/common/util/TextTable", "column");
   }
   public static net.neoforged.neoforge.common.util.TextTable.Column column(java.lang.String p0, net.neoforged.neoforge.common.util.TextTable.Alignment p1) {
      return (net.neoforged.neoforge.common.util.TextTable.Column)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.util.TextTable.Column.class, null, TextTable.class, "net/neoforged/neoforge/common/util/TextTable", "column");
   }
   public java.lang.String build(java.lang.String p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, TextTable.class, "net/neoforged/neoforge/common/util/TextTable", "build");
   }
   public void append(java.lang.StringBuilder p0, java.lang.String p1) {
   }
   private void printSeparators(java.lang.StringBuilder p0) {
   }
   private void printRow(java.lang.StringBuilder p0, java.util.List<java.lang.String> p1) {
   }
   public void add(java.lang.Object... p0) {
   }
   public void clear() {
   }
   public java.util.List<net.neoforged.neoforge.common.util.TextTable.Column> getColumns() {
      return this.columns;
   }

   public enum Alignment {
      LEFT, CENTER, RIGHT;
      private Alignment() {
      }
   }

   public static class Column {
      private java.lang.String header;
      private int width;
      private net.neoforged.neoforge.common.util.TextTable.Alignment alignment;
      public Column(java.lang.String p0) {
      }
      public Column(java.lang.String p0, net.neoforged.neoforge.common.util.TextTable.Alignment p1) {
      }
      public java.lang.String formatHeader(java.lang.String p0) {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, TextTable.Column.class, "net/neoforged/neoforge/common/util/TextTable$Column", "formatHeader");
      }
      public java.lang.String format(java.lang.String p0, java.lang.String p1) {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, TextTable.Column.class, "net/neoforged/neoforge/common/util/TextTable$Column", "format");
      }
      public java.lang.String getSeparator(char p0) {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, TextTable.Column.class, "net/neoforged/neoforge/common/util/TextTable$Column", "getSeparator");
      }
      public void fit(java.lang.String p0) {
      }
      public void resetWidth() {
      }
      public int getWidth() {
         return this.width;
      }
   }

   public static class Row {
      private java.util.ArrayList<java.lang.String> values;
      public Row() {
         this.values = null;
      }
      public java.util.List<java.lang.String> format(java.util.List<net.neoforged.neoforge.common.util.TextTable.Column> p0, java.lang.String p1) {
         return (java.util.List<java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, TextTable.Row.class, "net/neoforged/neoforge/common/util/TextTable$Row", "format");
      }
   }
}
