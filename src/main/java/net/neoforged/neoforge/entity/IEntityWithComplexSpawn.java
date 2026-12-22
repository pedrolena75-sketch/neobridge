package net.neoforged.neoforge.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;

/** Entidades com dados extras no spawn. O NeoBridge envia-os num pacote proprio logo apos o spawn (ver ComplexSpawnBridge). */
public interface IEntityWithComplexSpawn {
   void writeSpawnData(RegistryFriendlyByteBuf buffer);

   void readSpawnData(RegistryFriendlyByteBuf additionalData);
}
