package dev.neobridge.mixin.ext;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.extensions.IPlayerExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class PlayerExtensionMixin implements IPlayerExtension {
}
