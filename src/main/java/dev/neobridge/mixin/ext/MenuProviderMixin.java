package dev.neobridge.mixin.ext;

import net.minecraft.world.MenuProvider;
import net.neoforged.neoforge.client.extensions.IMenuProviderExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MenuProvider.class)
public interface MenuProviderMixin extends IMenuProviderExtension {
}
