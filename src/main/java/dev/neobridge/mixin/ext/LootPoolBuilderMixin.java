package dev.neobridge.mixin.ext;

import dev.neobridge.compat.LootPoolExt;
import net.minecraft.world.level.storage.loot.LootPool;
import org.spongepowered.asm.mixin.Mixin;

// Nomes de pools sao do NeoForge; o vanilla nao os guarda. O metodo vive em LootPoolExt.BuilderNamed como default de
// interface: assim nao choca com o do Porting Lib Loot, que implementa os nomes a serio. Este mixin so o pendura.
@Mixin(LootPool.Builder.class)
public abstract class LootPoolBuilderMixin implements LootPoolExt.BuilderNamed {
}
