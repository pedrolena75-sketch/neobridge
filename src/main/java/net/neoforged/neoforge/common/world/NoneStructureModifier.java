package net.neoforged.neoforge.common.world;

public class NoneStructureModifier implements net.neoforged.neoforge.common.world.StructureModifier {
   public static final net.neoforged.neoforge.common.world.NoneStructureModifier INSTANCE = null;
   public NoneStructureModifier() {
   }
   public void modify(net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure> p0, net.neoforged.neoforge.common.world.StructureModifier.Phase p1, net.neoforged.neoforge.common.world.ModifiableStructureInfo.StructureInfo.Builder p2) {
   }
   public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier> codec() {
      return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.StructureModifier>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, NoneStructureModifier.class, "net/neoforged/neoforge/common/world/NoneStructureModifier", "codec");
   }
}
