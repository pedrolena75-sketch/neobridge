package net.neoforged.neoforge.common.util;

public final class InsertingContents implements net.minecraft.network.chat.ComponentContents {
   private int index;
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.util.InsertingContents> CODEC = null;
   public static final net.minecraft.network.chat.ComponentContents.Type<net.neoforged.neoforge.common.util.InsertingContents> TYPE = null;
   private static final java.lang.ThreadLocal<java.util.Deque<net.minecraft.network.chat.contents.TranslatableContents>> TRANSLATION_STACK = null;
   public InsertingContents(int p0) {
      this.index = p0;
   }
   public static boolean pushTranslation(net.minecraft.network.chat.contents.TranslatableContents p0) {
      return false;
   }
   public static void popTranslation() {
   }
   public <T> java.util.Optional<T> visit(net.minecraft.network.chat.FormattedText.ContentConsumer<T> p0) {
      return (java.util.Optional<T>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, InsertingContents.class, "net/neoforged/neoforge/common/util/InsertingContents", "visit");
   }
   public <T> java.util.Optional<T> visit(net.minecraft.network.chat.FormattedText.StyledContentConsumer<T> p0, net.minecraft.network.chat.Style p1) {
      return (java.util.Optional<T>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, InsertingContents.class, "net/neoforged/neoforge/common/util/InsertingContents", "visit");
   }
   public net.minecraft.network.chat.ComponentContents.Type<?> type() {
      return (net.minecraft.network.chat.ComponentContents.Type<?>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.ComponentContents.Type.class, this, InsertingContents.class, "net/neoforged/neoforge/common/util/InsertingContents", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, InsertingContents.class, "net/neoforged/neoforge/common/util/InsertingContents", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public int index() {
      return 0;
   }
}
