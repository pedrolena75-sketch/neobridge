package dev.neobridge.mixin.ext;

import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.neoforge.common.extensions.IPacketFlowExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PacketFlow.class)
public abstract class PacketFlowExtensionMixin implements IPacketFlowExtension {
}
