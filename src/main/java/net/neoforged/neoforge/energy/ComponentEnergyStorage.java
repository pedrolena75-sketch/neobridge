package net.neoforged.neoforge.energy;

public class ComponentEnergyStorage implements net.neoforged.neoforge.energy.IEnergyStorage {
   protected net.neoforged.neoforge.common.MutableDataComponentHolder parent;
   protected net.minecraft.core.component.DataComponentType<java.lang.Integer> energyComponent;
   protected int capacity;
   protected int maxReceive;
   protected int maxExtract;
   public ComponentEnergyStorage(net.neoforged.neoforge.common.MutableDataComponentHolder p0, net.minecraft.core.component.DataComponentType<java.lang.Integer> p1, int p2, int p3, int p4) {
      this.parent = p0;
      this.energyComponent = p1;
      this.capacity = p2;
      this.maxReceive = p3;
      this.maxExtract = p4;
   }
   public ComponentEnergyStorage(net.neoforged.neoforge.common.MutableDataComponentHolder p0, net.minecraft.core.component.DataComponentType<java.lang.Integer> p1, int p2, int p3) {
      this.parent = p0;
      this.energyComponent = p1;
      this.capacity = p2;
      this.maxReceive = p3;
      this.maxExtract = 0;
   }
   public ComponentEnergyStorage(net.neoforged.neoforge.common.MutableDataComponentHolder p0, net.minecraft.core.component.DataComponentType<java.lang.Integer> p1, int p2) {
      this.parent = p0;
      this.energyComponent = p1;
      this.capacity = p2;
      this.maxReceive = 0;
      this.maxExtract = 0;
   }
   public int receiveEnergy(int p0, boolean p1) {
      return 0;
   }
   public int extractEnergy(int p0, boolean p1) {
      return 0;
   }
   public int getEnergyStored() {
      return 0;
   }
   public int getMaxEnergyStored() {
      return 0;
   }
   public boolean canExtract() {
      return false;
   }
   public boolean canReceive() {
      return false;
   }
   protected void setEnergy(int p0) {
   }
}
