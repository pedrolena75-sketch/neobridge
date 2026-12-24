package net.neoforged.neoforge.gametest;

public class BlockPosValueConverter implements joptsimple.ValueConverter<net.minecraft.core.BlockPos> {
   public BlockPosValueConverter() {
   }
   public net.minecraft.core.BlockPos convert(java.lang.String p0) {
      return (net.minecraft.core.BlockPos)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.BlockPos.class, this, BlockPosValueConverter.class, "net/neoforged/neoforge/gametest/BlockPosValueConverter", "convert");
   }
   public java.lang.Class<net.minecraft.core.BlockPos> valueType() {
      return (java.lang.Class<net.minecraft.core.BlockPos>)dev.neobridge.runtime.LateLink.stub(java.lang.Class.class, this, BlockPosValueConverter.class, "net/neoforged/neoforge/gametest/BlockPosValueConverter", "valueType");
   }
   public java.lang.String valuePattern() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, BlockPosValueConverter.class, "net/neoforged/neoforge/gametest/BlockPosValueConverter", "valuePattern");
   }
}
