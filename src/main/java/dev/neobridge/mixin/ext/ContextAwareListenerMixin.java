package dev.neobridge.mixin.ext;

import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import org.spongepowered.asm.mixin.Mixin;

/** Vazio: serve para o ExtensionBridgePlugin passar nesta classe e por-lhe o ContextAwareReloadListener como mae, como no NeoForge. */
@Mixin(SimplePreparableReloadListener.class)
public abstract class ContextAwareListenerMixin {
}
