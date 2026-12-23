package net.neoforged.neoforge.common.world.chunk;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

/**
 * Carregamento forcado de chunks: usa o setChunkForced vanilla (o mesmo do comando /forceload).
 *
 * <p>O vanilla so sabe "forcado ou nao" e nao conta quem o pediu, por isso os donos contam-se aqui: o chunk so se
 * desforca quando o ultimo dono larga. Sem isto, tirar um dos dois chunk loaders de um chunk descarregava-o debaixo do
 * outro.
 *
 * <p>A conta e por mundo e por chunk, num conjunto so para todos os controladores, mas cada pedido guarda o controlador
 * que o fez. Se cada controlador tivesse a sua propria conta, o primeiro a largar desforcava o chunk debaixo dos
 * outros; e se os pedidos nao trouxessem o controlador, dois controladores com o mesmo dono contavam como um e largar
 * um deles desforcava na mesma. E o mundo e a chave de um mapa fraco, para a conta de um mundo que se fechou se ir
 * embora com ele (senao, ao entrar noutro mundo, um dono igual ao de la encontrava-se a si proprio e o chunk nem
 * chegava a ser forcado).
 *
 * <p>shortcut: so se sabe dos donos desta sessao. Um chunk forcado numa sessao anterior nao tem donos conhecidos, por
 * isso o primeiro a larga-lo desforca-o, que e o que acontecia antes de haver esta conta; e um chunk posto a mao com
 * /forceload tambem se desforca se um mod pedir e largar o mesmo chunk. Subir para SavedData se isto vier a incomodar.
 *
 * <p>shortcut: o LoadingValidationCallback nunca e chamado, subir se algum mod precisar de validar os seus tickets ao
 * carregar o mundo.
 */
public record TicketController(ResourceLocation id, LoadingValidationCallback callback) {
   /** Quem pediu cada chunk, por mundo: o mapa de fora e fraco, o de dentro tem o chunk por chave. */
   private static final Map<ServerLevel, Map<Long, Set<TicketController.Owner>>> OWNERS = Collections.synchronizedMap(new WeakHashMap<>());
   /** Dono nulo, para contar como um dono so e nao se confundir com nenhum objeto do mod. */
   private static final Object ANONYMOUS = new Object();

   /** Um pedido: que controlador o fez e por conta de quem. */
   private record Owner(ResourceLocation controller, Object who) {
   }

   public TicketController(ResourceLocation id) {
      this(id, null);
   }

   public boolean forceChunk(ServerLevel level, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      // immutable: um MutableBlockPos mudado depois disto nunca mais se encontrava para ser removido
      return this.force(level, owner == null ? null : owner.immutable(), chunkX, chunkZ, add);
   }

   public boolean forceChunk(ServerLevel level, Entity owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      // pelo UUID: a mesma entidade relida do save e outro objeto
      return this.force(level, owner == null ? null : owner.getUUID(), chunkX, chunkZ, add);
   }

   public boolean forceChunk(ServerLevel level, UUID owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      return this.force(level, owner, chunkX, chunkZ, add);
   }

   /** O conjunto e de todos os controladores, mas cada pedido traz o seu: ver o javadoc da classe. */
   private boolean force(ServerLevel level, Object owner, int chunkX, int chunkZ, boolean add) {
      Map<Long, Set<TicketController.Owner>> byChunk = OWNERS.computeIfAbsent(level, l -> new ConcurrentHashMap<>());
      long packed = ChunkPos.asLong(chunkX, chunkZ);
      Set<TicketController.Owner> owners = byChunk.computeIfAbsent(packed, k -> ConcurrentHashMap.newKeySet());
      TicketController.Owner who = new TicketController.Owner(this.id, owner == null ? ANONYMOUS : owner);
      if (add) {
         owners.add(who);
         return level.setChunkForced(chunkX, chunkZ, true);
      }

      owners.remove(who);
      // vazio tambem quando este dono nao era conhecido (sessao anterior): ai desforca-se, como o codigo antigo fazia
      if (!owners.isEmpty()) {
         return false;
      }

      byChunk.remove(packed);
      return level.setChunkForced(chunkX, chunkZ, false);
   }
}
