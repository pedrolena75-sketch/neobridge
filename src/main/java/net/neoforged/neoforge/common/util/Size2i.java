package net.neoforged.neoforge.common.util;

public final class Size2i {
   public final int width;
   public final int height;

   public Size2i(int width, int height) {
      this.width = width;
      this.height = height;
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof Size2i other && other.width == this.width && other.height == this.height;
   }

   @Override
   public int hashCode() {
      return 31 * this.width + this.height;
   }

   @Override
   public String toString() {
      return "Size2i{width=" + this.width + ", height=" + this.height + "}";
   }
}
