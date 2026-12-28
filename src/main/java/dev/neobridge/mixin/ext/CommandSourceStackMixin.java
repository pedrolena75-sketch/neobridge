package dev.neobridge.mixin.ext;

import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.common.extensions.ICommandSourceStackExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CommandSourceStack.class)
public abstract class CommandSourceStackMixin implements ICommandSourceStackExtension {
}
