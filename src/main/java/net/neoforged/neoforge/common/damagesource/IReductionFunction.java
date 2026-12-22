package net.neoforged.neoforge.common.damagesource;

@FunctionalInterface
public interface IReductionFunction {
   float modify(DamageContainer container, float reductionIn);
}
