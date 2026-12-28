package net.neoforged.neoforge.common.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Tabela de texto em markdown, para logs e comandos. */
public class TextTable {
   private final List<TextTable.Column> columns;
   private final List<TextTable.Row> rows = new ArrayList<>();

   public TextTable(List<TextTable.Column> columns) {
      this.columns = List.copyOf(columns);
   }

   public static TextTable.Column column(String header) {
      return new TextTable.Column(header);
   }

   public static TextTable.Column column(String header, TextTable.Alignment alignment) {
      return new TextTable.Column(header, alignment);
   }

   public String build(String lineEnding) {
      StringBuilder out = new StringBuilder();
      this.append(out, lineEnding);
      return out.toString();
   }

   public void append(StringBuilder out, String lineEnding) {
      for (TextTable.Column column : this.columns) {
         column.resetWidth();
      }
      for (TextTable.Row row : this.rows) {
         for (int i = 0; i < this.columns.size(); i++) {
            this.columns.get(i).fit(row.values.get(i));
         }
      }
      this.printRow(out, this.columns.stream().map(column -> column.formatHeader(" ")).toList());
      out.append(lineEnding);
      this.columns.forEach(column -> out.append(column.alignment == TextTable.Alignment.RIGHT ? "| " : "|:")
         .append(column.getSeparator('-'))
         .append(column.alignment == TextTable.Alignment.LEFT ? ' ' : ':'));
      out.append('|');
      out.append(lineEnding);
      for (TextTable.Row row : this.rows) {
         this.printRow(out, row.format(this.columns, " "));
         out.append(lineEnding);
      }
   }

   private void printRow(StringBuilder out, List<String> cells) {
      out.append("| ").append(String.join(" | ", cells)).append(" |");
   }

   public void add(Object... values) {
      if (values.length != this.columns.size()) {
         throw new IllegalArgumentException("A linha tem " + values.length + " valores e a tabela " + this.columns.size() + " colunas");
      }
      TextTable.Row row = new TextTable.Row();
      Arrays.stream(values).map(Objects::toString).forEach(row.values::add);
      this.rows.add(row);
   }

   public void clear() {
      this.rows.clear();
   }

   public List<TextTable.Column> getColumns() {
      return this.columns;
   }

   public enum Alignment {
      LEFT,
      CENTER,
      RIGHT
   }

   public static class Column {
      private final String header;
      private int width;
      private final TextTable.Alignment alignment;

      public Column(String header) {
         this(header, TextTable.Alignment.LEFT);
      }

      public Column(String header, TextTable.Alignment alignment) {
         this.header = header;
         this.width = header.length();
         this.alignment = alignment;
      }

      public String formatHeader(String padding) {
         return this.format(this.header, padding);
      }

      public String format(String value, String padding) {
         String fill = padding.isEmpty() ? " " : padding;
         int missing = Math.max(0, this.width - value.length());
         int left = switch (this.alignment) {
            case LEFT -> 0;
            case CENTER -> missing / 2;
            case RIGHT -> missing;
         };
         return fill.repeat(left) + value + fill.repeat(missing - left);
      }

      public String getSeparator(char character) {
         return String.valueOf(character).repeat(this.width);
      }

      public void fit(String value) {
         this.width = Math.max(this.width, value.length());
      }

      public void resetWidth() {
         this.width = this.header.length();
      }

      public int getWidth() {
         return this.width;
      }
   }

   public static class Row {
      private final ArrayList<String> values = new ArrayList<>();

      public List<String> format(List<TextTable.Column> columns, String padding) {
         List<String> cells = new ArrayList<>();
         for (int i = 0; i < columns.size(); i++) {
            cells.add(columns.get(i).format(this.values.get(i), padding));
         }
         return cells;
      }
   }
}
