/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;

/** Atributo ligado/desligado: liga-se com ADD_VALUE positivo e desliga-se a forca com ADD_MULTIPLIED_TOTAL de -1. */
public class BooleanAttribute extends Attribute {
   public BooleanAttribute(String descriptionId, boolean defaultValue) {
      super(descriptionId, defaultValue ? 1.0 : 0.0);
   }

   @Override
   public double sanitizeValue(double value) {
      return value > 0.0 ? 1.0 : 0.0;
   }

   public MutableComponent toValueComponent(AttributeModifier.Operation op, double value, TooltipFlag flag) {
      if (op == null) {
         return value > 0.0 ? text("enabled", "Enabled") : text("disabled", "Disabled");
      } else if (op == AttributeModifier.Operation.ADD_VALUE && value > 0.0) {
         return text("enable", "Enables");
      } else if (op == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL && value == -1.0) {
         return text("disable", "Disables");
      } else {
         return text("invalid", "Invalid");
      }
   }

   private static MutableComponent text(String key, String fallback) {
      return Component.translatableWithFallback("neoforge.value.boolean." + key, fallback);
   }

   public MutableComponent toComponent(AttributeModifier modifier, TooltipFlag flag) {
      return Component.translatableWithFallback(
            "neoforge.modifier.bool",
            "%s %s",
            this.toValueComponent(modifier.operation(), modifier.amount(), flag),
            Component.translatable(this.getDescriptionId())
         )
         .withStyle(this.getStyle(modifier.amount() > 0.0));
   }
}
