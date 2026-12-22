package dev.neobridge.mixin;

import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Como no NeoForge: a "Server thread" pertence a SidedThreadGroups.SERVER (o AE2 verifica o grupo da thread)
@Mixin(MinecraftServer.class)
public abstract class ServerThreadGroupMixin {
   @Redirect(method = "spin", at = @At(value = "NEW", target = "(Ljava/lang/Runnable;Ljava/lang/String;)Ljava/lang/Thread;"), require = 0)
   private static Thread neobridge$serverThreadGroup(Runnable runnable, String name) {
      return new Thread(SidedThreadGroups.SERVER, runnable, name);
   }
}
