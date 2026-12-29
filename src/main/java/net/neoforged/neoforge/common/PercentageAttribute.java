/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.common.extensions.IAttributeExtension;

/** Atributo cujo valor se mostra em percentagem. */
public class PercentageAttribute extends RangedAttribute {
   protected final double scaleFactor;

   public PercentageAttribute(String descriptionId, double defaultValue, double min, double max, double scaleFactor) {
      super(descriptionId, defaultValue, min, max);
      this.scaleFactor = scaleFactor;
   }

   public PercentageAttribute(String descriptionId, double defaultValue, double min, double max) {
      this(descriptionId, defaultValue, min, max, 100.0);
   }

   public MutableComponent toValueComponent(AttributeModifier.Operation op, double value, TooltipFlag flag) {
      // so somar usa a escala do atributo; as multiplicacoes sao sempre percentagens normais
      double scale = op == null || op == AttributeModifier.Operation.ADD_VALUE ? this.scaleFactor : 100.0;
      return Component.translatableWithFallback("neoforge.value.percent", "%s%%", IAttributeExtension.FORMAT.format(value * scale));
   }
}
