package net.neoforged.neoforge.common.world;

public class NoneStructureModifier implements net.neoforged.neoforge.common.world.StructureModifier {
   public static final net.neoforged.neoforge.common.world.NoneStructureModifier INSTANCE = new net.neoforged.neoforge.common.world.NoneStructureModifier();
   public NoneStructureModifier() {
   }
   public void modify(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure> p0, net.neoforged.neoforge.common.world.StructureModifier.Phase p1, net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder p2) {
   }
   public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier> codec() {
      return com.mojang.serialization.MapCodec.unit(INSTANCE);
   }
}
