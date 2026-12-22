package dev.neobridge.mixin.ext.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Screen.class)
public abstract class ScreenMixin {
   @Shadow
   protected Minecraft minecraft;

   public Minecraft getMinecraft() {
      return this.minecraft;
   }
}
