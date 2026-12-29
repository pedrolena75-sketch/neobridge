package net.neoforged.neoforge.client.extensions.common;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/** Como um efeito aparece no ecra e no inventario. Os metodos render... devolvem true se ja desenharam. */
public interface IClientMobEffectExtensions {
   IClientMobEffectExtensions DEFAULT = new IClientMobEffectExtensions() {
   };
   Map<MobEffect, IClientMobEffectExtensions> NEOBRIDGE$BY_EFFECT = new IdentityHashMap<>();

   static boolean neobridge$any() {
      return !NEOBRIDGE$BY_EFFECT.isEmpty();
   }

   static IClientMobEffectExtensions of(MobEffectInstance instance) {
      return of(instance.getEffect().value());
   }

   static IClientMobEffectExtensions of(MobEffect effect) {
      return NEOBRIDGE$BY_EFFECT.getOrDefault(effect, DEFAULT);
   }

   default boolean isVisibleInInventory(MobEffectInstance instance) {
      return true;
   }

   default boolean isVisibleInGui(MobEffectInstance instance) {
      return true;
   }

   default boolean renderInventoryIcon(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, GuiGraphics graphics, int x, int y, int blitOffset) {
      return false;
   }

   default boolean renderInventoryText(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, GuiGraphics graphics, int x, int y, int blitOffset) {
      return false;
   }

   default boolean renderGuiIcon(MobEffectInstance instance, Gui gui, GuiGraphics graphics, int x, int y, float z, float alpha) {
      return false;
   }
}
