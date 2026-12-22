package dev.neobridge.mixin.ext;

import net.minecraft.world.level.block.BaseRailBlock;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BaseRailBlock.class)
public abstract class BaseRailBlockExtensionMixin implements IBaseRailBlockExtension {
}
