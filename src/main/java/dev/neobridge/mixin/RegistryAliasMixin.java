package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.neobridge.compat.RegistryAliases;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Faz valer o addAlias dos mods: quando o registo nao encontra um id, experimenta-se o id novo antes de desistir.
 * O DefaultedMappedRegistry (os blocos e os itens) chama primeiro o metodo daqui e so depois devolve o valor por
 * omissao, por isso o alias chega a tempo de evitar que um bloco de um mundo antigo vire ar.
 *
 * E um @ModifyReturnValue de proposito: isto entra em metodos muito chamados, e um @Inject ainda alocava um objeto
 * de callback em cada procura do registo.
 */
@Mixin(MappedRegistry.class)
public abstract class RegistryAliasMixin<T> {
   @ModifyReturnValue(method = "get(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;", at = @At("RETURN"))
   private T neobridge$aliasValue(T value, ResourceLocation name) {
      ResourceLocation real = this.neobridge$alias(name, value != null);
      return real == null ? value : this.neobridge$self().get(real);
   }

   @ModifyReturnValue(method = "getHolder(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;", at = @At("RETURN"))
   private Optional<Holder.Reference<T>> neobridge$aliasHolder(Optional<Holder.Reference<T>> value, ResourceLocation name) {
      ResourceLocation real = this.neobridge$alias(name, value.isPresent());
      return real == null ? value : this.neobridge$self().getHolder(real);
   }

   @ModifyReturnValue(method = "containsKey(Lnet/minecraft/resources/ResourceLocation;)Z", at = @At("RETURN"))
   private boolean neobridge$aliasContains(boolean value, ResourceLocation name) {
      ResourceLocation real = this.neobridge$alias(name, value);
      return real == null ? value : this.neobridge$self().containsKey(real);
   }

   private ResourceLocation neobridge$alias(ResourceLocation name, boolean found) {
      return found || RegistryAliases.none() ? null : RegistryAliases.resolve(this.neobridge$self().key().location(), name);
   }

   @SuppressWarnings("unchecked")
   private Registry<T> neobridge$self() {
      return (Registry<T>)(Object)this;
   }
}
