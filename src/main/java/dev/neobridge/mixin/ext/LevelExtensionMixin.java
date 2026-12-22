package dev.neobridge.mixin.ext;

import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelExtensionMixin implements ILevelExtension {
}
