package dev.neobridge.ext;

import java.util.Collection;
import net.minecraft.world.level.block.entity.BlockEntity;

/** O Level.addFreshBlockEntities do NeoForge: ha mixins de mods presos a ele (HammerLib, ApexCore). */
public interface FreshBlockEntities {
   void addFreshBlockEntities(Collection<BlockEntity> blockEntities);
}
