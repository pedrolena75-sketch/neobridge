package net.neoforged.neoforge.common.world;

public interface PieceBeardifierModifier {
   public abstract net.minecraft.world.level.levelgen.structure.BoundingBox getBeardifierBox();
   public abstract net.minecraft.world.level.levelgen.structure.TerrainAdjustment getTerrainAdjustment();
   public abstract int getGroundLevelDelta();
}
