/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.event;

import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.particle.ParticleEngine.SpriteParticleRegistration;
import net.minecraft.client.particle.ParticleProvider.Sprite;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterParticleProvidersEvent extends Event implements IModBusEvent {
   public RegisterParticleProvidersEvent() {
   }

   public RegisterParticleProvidersEvent(ParticleEngine particleEngine) {
   }

   public <T extends ParticleOptions> void registerSpecial(ParticleType<T> type, ParticleProvider<T> provider) {
      ParticleFactoryRegistry.getInstance().register(type, provider);
   }

   public <T extends ParticleOptions> void registerSprite(ParticleType<T> type, Sprite<T> sprite) {
      ParticleFactoryRegistry.getInstance().register(type, spriteSet -> (options, level, x, y, z, dx, dy, dz) -> {
         TextureSheetParticle particle = sprite.createParticle(options, level, x, y, z, dx, dy, dz);
         if (particle != null) {
            particle.pickSprite(spriteSet);
         }

         return particle;
      });
   }

   public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type, SpriteParticleRegistration<T> registration) {
      ParticleFactoryRegistry.getInstance().register(type, registration::create);
   }
}
