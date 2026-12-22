package dev.neobridge.mixin.ext;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Item.class)
public abstract class ItemExtensionMixin implements IItemExtension {
}
