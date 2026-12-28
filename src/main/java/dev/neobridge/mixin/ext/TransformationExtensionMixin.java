package dev.neobridge.mixin.ext;

import com.mojang.math.Transformation;
import net.neoforged.neoforge.common.extensions.ITransformationExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Transformation.class)
public abstract class TransformationExtensionMixin implements ITransformationExtension {
}
