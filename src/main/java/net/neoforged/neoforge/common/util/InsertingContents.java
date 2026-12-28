package net.neoforged.neoforge.common.util;

public final class InsertingContents implements net.minecraft.network.chat.ComponentContents {
   private int index;
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.util.InsertingContents> CODEC = net.minecraft.util.ExtraCodecs.NON_NEGATIVE_INT
      .fieldOf("index")
      .xmap(InsertingContents::new, InsertingContents::index);
   public static final net.minecraft.network.chat.ComponentContents.Type<net.neoforged.neoforge.common.util.InsertingContents> TYPE = new net.minecraft.network.chat.ComponentContents.Type<>(CODEC, "neoforge:inserting");
   private static final java.lang.ThreadLocal<java.util.Deque<net.minecraft.network.chat.contents.TranslatableContents>> TRANSLATION_STACK = ThreadLocal.withInitial(java.util.ArrayDeque::new);
   public InsertingContents(int p0) {
      this.index = p0;
   }
   public static boolean pushTranslation(net.minecraft.network.chat.contents.TranslatableContents p0) {
      java.util.Deque<net.minecraft.network.chat.contents.TranslatableContents> stack = TRANSLATION_STACK.get();
      for (net.minecraft.network.chat.contents.TranslatableContents other : stack) {
         if (other == p0) {
            return false;
         }
      }
      stack.push(p0);
      return true;
   }
   public static void popTranslation() {
      TRANSLATION_STACK.get().pop();
   }
   public <T> java.util.Optional<T> visit(net.minecraft.network.chat.FormattedText.ContentConsumer<T> p0) {
      Object value = neobridge$argument();
      return value instanceof net.minecraft.network.chat.FormattedText text ? text.visit(p0) : p0.accept(value.toString());
   }
   public <T> java.util.Optional<T> visit(net.minecraft.network.chat.FormattedText.StyledContentConsumer<T> p0, net.minecraft.network.chat.Style p1) {
      Object value = neobridge$argument();
      return value instanceof net.minecraft.network.chat.FormattedText text ? text.visit(p0, p1) : p0.accept(p1, value.toString());
   }
   public net.minecraft.network.chat.ComponentContents.Type<?> type() {
      return TYPE;
   }
   public final java.lang.String toString() {
      return "InsertingContents[index=" + this.index + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.index);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof InsertingContents other && java.util.Objects.equals(this.index, other.index);
   }
   public int index() {
      return this.index;
   }
   /** O argumento numero {@code index} da traducao que se esta a escrever, ou "%1$s" fora de uma traducao. */
   private Object neobridge$argument() {
      net.minecraft.network.chat.contents.TranslatableContents translation = TRANSLATION_STACK.get().peek();
      return translation == null || this.index >= translation.getArgs().length ? "%" + (this.index + 1) + "$s" : translation.getArgs()[this.index];
   }
}
