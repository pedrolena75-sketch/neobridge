/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.capabilities;

/**
 * A "capability" do Forge: uma chave que representa uma interface (IItemHandler, IEnergyStorage, ...). No NeoForge isto
 * desapareceu e cada capability e um objeto proprio por tipo de alvo; aqui a chave e a propria interface, que e o que
 * os mods Forge usam para perguntar e para responder.
 */
public class Capability<T> {
   private final Class<T> type;
   private final String name;

   Capability(Class<T> type) {
      this.type = type;
      this.name = type.getName();
   }

   public Class<T> getType() {
      return this.type;
   }

   public String getName() {
      return this.name;
   }

   /** Como no Forge: existe sempre (no Forge podia nao existir se ninguem a registasse). */
   public boolean isRegistered() {
      return true;
   }

   public <R> net.neoforged.neoforge.common.util.LazyOptional<T> orEmpty(Capability<R> toCompare, net.neoforged.neoforge.common.util.LazyOptional<T> cap) {
      return this == toCompare ? cap : net.neoforged.neoforge.common.util.LazyOptional.empty();
   }

   @Override
   public String toString() {
      return "Capability[" + this.name + "]";
   }
}
