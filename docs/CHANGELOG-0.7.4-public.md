## 0.7.4 — The configuration phase, a folder of its own for Forge, parallel translation

**The configuration phase now works.** Between clicking "join" and the world appearing there is a phase where the server sends data to the client, and NeoBridge ignored it completely. Four mods were losing everything they sent there: `brandonscore:network`, `codechickenlib:internal`, `draconicevolution:network` and `mekanism:batch_security`.

- `RegisterConfigurationTasksEvent` and `ICustomConfigurationTask` now exist with the correct signatures. `register` takes `ConfigurationTask`, vanilla's own interface — with the wrong type the mods hit `NoSuchMethodError`.
- Mod tasks go into **vanilla's queue** instead of being run outside it. Only that way does vanilla set `currentTask`, so the `finishCurrentTask` the tasks call at the end stops throwing.
- A payload the client has not registered is never sent: a client without the mod would be dropped from the connection on receiving an unknown one.

**Forge mods get a folder of their own.** There is now a `forge-mods` folder next to `neoforge-mods`. What decides whether a jar is Forge is still its contents, not the folder — a Forge mod left in `neoforge-mods` keeps working exactly as before.

**Parallel translation.** Jars are translated up to 4 at a time instead of one by one. Capped at 4 on purpose: each jar being translated holds its classes in memory, and a large modpack brings dozens.

### Fixes

- **NeoBridge was breaking Porting Lib Loot.** `LootPool.getName()` and `LootPool.Builder.name()` were NeoBridge stubs returning `null`, and the Mixin gave them priority over Porting Lib Loot, which implements pool names properly. Nobody could read loot pool names. They are interface `default` methods now, so a real implementation wins; without Porting Lib they still return `null` as before.
- `MixinTargets.MOD` kept the previous jar's mod id when a jar failed to translate. It is cleared in a `finally` now — required once pool threads are reused.
- When one jar failed to translate, the others were left mid-write while the work folder was deleted, and the cleanup error hid the real one.

### Tested

- Dedicated server with a real client connecting: **2 configuration tasks queued**, no errors on either side, `joined the game`. Before the queue fix those same two tasks ran but threw `IllegalStateException: Unexpected request for task finish, current task: null`.
- Two Forge mods (Better Advancements, Clumps) in the new `forge-mods` folder: detected and built.
- **A full modpack, 183 Fabric mods + 20 NeoForge**, up to the title screen: the same 22 mods built as in normal play, identical list, no `overwrite conflict` from NeoBridge, no configuration payload lost.

### Still missing

- Capabilities attached to entities and to ItemStacks are still not saved; only the BlockEntity ones.
- `SimpleChannel` (the networking of older Forge mods) is still the biggest remaining gap on a server.
- `CompositeModel` and `ModelDataManager` (CodeChickenLib) and `DeferredSpawnEggItem` (Mekanism) are still not emulated.

---

## 0.7.4 (portugues)

**A fase de configuracao passa a funcionar.** Entre o jogador carregar em "entrar" e o mundo aparecer ha uma fase em que o servidor manda dados ao cliente, e o NeoBridge ignorava-a por completo. Quatro mods perdiam o que mandavam: `brandonscore:network`, `codechickenlib:internal`, `draconicevolution:network` e `mekanism:batch_security`.

- O `RegisterConfigurationTasksEvent` e o `ICustomConfigurationTask` passam a existir com as assinaturas certas. O `register` leva `ConfigurationTask`, a interface da vanilla — com o tipo errado os mods apanhavam `NoSuchMethodError`.
- As tarefas dos mods vao para a **fila da vanilla**, em vez de serem corridas por fora. So assim e a vanilla que poe o `currentTask`, e o `finishCurrentTask` que as tarefas chamam no fim deixa de rebentar.
- Um payload que o cliente nao tenha registado nao sai: um cliente sem o mod cairia da ligacao ao receber um desconhecido.

**Mods Forge em pasta propria.** Ha agora uma pasta `forge-mods`, ao lado da `neoforge-mods`. Quem decide se um jar e Forge continua a ser o conteudo dele, nao a pasta — um mod Forge posto na `neoforge-mods` continua a funcionar na mesma.

**Traducao em paralelo.** Os jars passam a ser traduzidos ate 4 ao mesmo tempo, em vez de um de cada vez. Ficou travado nas 4 de proposito, porque cada jar em traducao tem as classes dele em memoria e um modpack grande traz dezenas.

### Correcoes

- **O NeoBridge estava a estragar o Porting Lib Loot.** Os metodos `LootPool.getName()` e `LootPool.Builder.name()` eram stubs do NeoBridge que devolviam `null`, e o Mixin dava-lhes a vitoria sobre os do Porting Lib Loot, que implementa os nomes de pool a serio. Resultado: ninguem conseguia ler nomes de pools de loot. Agora sao `default` de interface, por isso quem os implementar de verdade ganha, e sem Porting Lib continuam a devolver `null` como antes.
- O `MixinTargets.MOD` ficava com o modId do jar anterior se a traducao de um jar rebentasse. Passa a ser limpo num `finally`.
- Se um jar falhasse a traducao, os outros ficavam a meio da escrita enquanto a pasta de trabalho era apagada, e o erro da limpeza tapava o erro verdadeiro.

### Testado

- Servidor dedicado + cliente a ligar-se de verdade: **2 tarefas de configuracao na fila**, zero erros dos dois lados, `joined the game`.
- Os dois mods Forge do teste (Better Advancements e Clumps) na pasta `forge-mods` nova: detetados e construidos.
- **Modpack completo, 183 mods Fabric + 20 NeoForge**, ate ao ecra inicial: os mesmos 22 mods construidos, lista identica, nenhum `overwrite conflict` do NeoBridge, nenhum payload de configuracao perdido.

### Por fazer

- As capabilities penduradas em entidades e em ItemStack continuam sem se guardar; so as dos BlockEntity.
- O `SimpleChannel` (a rede dos mods Forge mais antigos) continua a ser o maior buraco que resta num servidor.
- `CompositeModel` e `ModelDataManager` (CodeChickenLib) e `DeferredSpawnEggItem` (Mekanism) continuam sem emulacao.
