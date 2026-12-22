package net.neoforged.neoforge.common.capabilities;

import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/** Um provider que tambem se guarda no save. O NeoBridge ainda nao guarda nada: ver o LEIA-ME. */
public interface ICapabilitySerializable<T extends Tag> extends ICapabilityProvider, INBTSerializable<T> {
}
