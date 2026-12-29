# NeoBridge

**Run NeoForge and Forge mods on Fabric.** NeoBridge loads them and translates their APIs, so
they work next to your Fabric mods in the same game. Minecraft **1.21.4** only, client and
dedicated server.

**Português:** [salta para o guia em português](#português) · Guias completos:
[English](docs/INSTALL-en.md) · [Português](docs/INSTALL-pt.md)

---

## English

### Requirements

| | |
|---|---|
| Minecraft | 1.21.4 |
| Loader | Fabric Loader 0.16.0 or newer |
| Required | Fabric API |
| Java | 21 or newer |

### How to install a NeoForge or Forge mod

1. Install **Fabric Loader** for 1.21.4 and drop **Fabric API** into `mods/`.
2. Drop the **NeoBridge jar** into `mods/`, next to Fabric API.
3. Start the game once and close it. NeoBridge creates the folders it needs.
4. Put your mods in the folders below and start the game again.

### Where the mods go

```
.minecraft/
├─ mods/            <- Fabric mods (and NeoBridge itself)
├─ neoforge-mods/   <- NeoForge mods
├─ forge-mods/      <- Forge mods
└─ .neobridge/      <- cache, do not touch
```

You do not have to sort them perfectly. NeoBridge reads each jar to decide what it actually is,
so a Forge jar put in `neoforge-mods/` still works — the two folders are only for tidiness.
**Dropping everything in `mods/` works too:** Fabric Loader ignores a jar that is not its own
and NeoBridge picks it up from there.

One exception: in `mods/`, a jar that contains a `fabric.mod.json` belongs to Fabric Loader and
NeoBridge leaves it alone. To run the NeoForge or Forge side of a **multiloader** jar, put it in
`neoforge-mods/` or `forge-mods/`, and not in `mods/` as well.

### Good to know

- The **first start after adding or changing mods is slower**: each jar is translated once and
  cached in `.neobridge/`, up to 4 jars at a time. Later starts are normal.
- A NeoForge mod needs its **NeoForge** dependencies, not the Fabric ones. Libraries bundled
  inside a mod are picked up automatically.
- A mod that cannot be loaded is never dropped in silence — the log says why.

### What works

Registries and `DeferredRegister`, config files, access transformers, mixins, the event bus
(`@SubscribeEvent`, `@EventBusSubscriber`, Forge's `TickEvent`), capabilities for items, fluids
and energy in both directions, networking including the configuration phase, and on the client
models, item transforms, creative tabs, key bindings, screens and resource packs.

### Known limits

- Forge networking (`SimpleChannel`, `EventNetworkChannel`) works, but `isRemotePresent` always
  says yes.
- These load but have no effect yet: food effects added through NeoForge's food builder, colours of
  modded spawn eggs, forced-chunk controllers, map decorations, recipe priorities, custom feature
  flags, structure modifiers, and OBJ or other custom model geometry.
- `MissingMappingsEvent`, `ModConfigEvent.Reloading` and data generation never run.
- Capabilities attached to item stacks are not saved (entities and block entities are).
- A mod made for another Minecraft version will not run. NeoBridge translates loaders, not
  versions.

### Troubleshooting

| Symptom | What to do |
|---|---|
| The game closes on startup | Open `logs/latest.log` and search for `NeoBridge`; the reason is printed there |
| A mod is missing in game | Search the log for the mod's file name — NeoBridge prints why it was left out |
| Changed mods, something is odd | Delete `.neobridge/` and start again to rebuild the cache |
| Reporting a problem | Attach `logs/latest.log` and the list of files in `mods/`, `neoforge-mods/` and `forge-mods/` |

Longer version with every step spelled out: **[docs/INSTALL-en.md](docs/INSTALL-en.md)**.

---

## Português

### O que precisas

| | |
|---|---|
| Minecraft | 1.21.4 |
| Loader | Fabric Loader 0.16.0 ou mais recente |
| Obrigatório | Fabric API |
| Java | 21 ou mais recente |

### Como instalar um mod NeoForge ou Forge

1. Instala o **Fabric Loader** para 1.21.4 e põe a **Fabric API** na pasta `mods/`.
2. Põe o **jar do NeoBridge** na `mods/`, ao lado da Fabric API.
3. Abre o jogo uma vez e fecha. O NeoBridge cria sozinho as pastas de que precisa.
4. Põe os teus mods nas pastas abaixo e abre o jogo outra vez.

### Onde vão os mods

```
.minecraft/
├─ mods/            <- mods Fabric (e o próprio NeoBridge)
├─ neoforge-mods/   <- mods NeoForge
├─ forge-mods/      <- mods Forge
└─ .neobridge/      <- cache, não mexer
```

Não precisas de acertar sempre. O NeoBridge olha para dentro de cada jar para saber o que é, por
isso um jar Forge posto em `neoforge-mods/` funciona na mesma — as duas pastas são só arrumação.
**Pôr tudo na `mods/` também resulta:** o Fabric Loader ignora um jar que não seja dele e o
NeoBridge trata dele a partir daí.

Uma exceção: na `mods/`, um jar que tenha `fabric.mod.json` lá dentro é do Fabric Loader e o
NeoBridge não lhe toca. Para usar o lado NeoForge ou Forge de um jar **multiloader**, põe-no em
`neoforge-mods/` ou `forge-mods/`, e não também na `mods/`.

### A saber

- O **primeiro arranque depois de mexeres nos mods é mais demorado**: cada jar é traduzido uma
  vez e guardado em `.neobridge/`, até 4 ao mesmo tempo. Os arranques seguintes são normais.
- Um mod NeoForge precisa das dependências **NeoForge** dele, não das versões Fabric. As
  bibliotecas que vêm dentro do próprio mod são apanhadas sozinhas.
- Um mod que não consiga carregar nunca desaparece em silêncio — o log diz porquê.

### O que funciona

Registos e `DeferredRegister`, ficheiros de configuração, access transformers, mixins, o
barramento de eventos (`@SubscribeEvent`, `@EventBusSubscriber` e o `TickEvent` do Forge),
capabilities de itens, fluidos e energia nos dois sentidos, rede incluindo a fase de
configuração, e no cliente modelos, transformações de itens, separadores do criativo, teclas,
ecrãs e resource packs.

### Limites conhecidos

- A rede do Forge (`SimpleChannel`, `EventNetworkChannel`) funciona, mas o `isRemotePresent` responde
  sempre que sim.
- Estas coisas carregam mas ainda não têm efeito: efeitos de comida postos pelo construtor de comida
  do NeoForge, cores dos ovos de mods, controladores de chunks forçados, decorações de mapa,
  prioridades de receitas, flags de funcionalidades próprias, modificadores de estruturas e modelos
  OBJ ou com outra geometria própria.
- O `MissingMappingsEvent`, o `ModConfigEvent.Reloading` e a geração de dados nunca correm.
- As capabilities penduradas em ItemStack não se guardam (as das entidades e dos block entity
  guardam-se).
- Um mod feito para outra versão do Minecraft não funciona. O NeoBridge traduz loaders, não
  versões.

### Resolver problemas

| Sintoma | O que fazer |
|---|---|
| O jogo fecha no arranque | Abre `logs/latest.log` e procura por `NeoBridge`; a razão está lá escrita |
| Falta um mod dentro do jogo | Procura o nome do ficheiro no log — o NeoBridge escreve porque é que o deixou de fora |
| Mexeste nos mods e algo está estranho | Apaga a pasta `.neobridge/` e abre outra vez para refazer a cache |
| Reportar um problema | Junta o `logs/latest.log` e a lista dos ficheiros em `mods/`, `neoforge-mods/` e `forge-mods/` |

Versão mais detalhada, passo a passo: **[docs/INSTALL-pt.md](docs/INSTALL-pt.md)**.

---

## Build

```
./gradlew build
```

The jar lands in `build/libs/`. Needs a JDK 21.

## License

NeoBridge's own code is MIT: see [LICENSE](LICENSE). The NeoForge and Minecraft Forge code it carries (`net/neoforged/`)
stays under the LGPL-2.1-only of its authors, and the bundled libraries keep their own licenses: see [NOTICE.md](NOTICE.md).

O código próprio do NeoBridge é MIT. O código do NeoForge e do Minecraft Forge que ele leva (`net/neoforged/`) continua
com a licença LGPL-2.1-only dos seus autores, e as bibliotecas embutidas mantêm as delas: ver [NOTICE.md](NOTICE.md).
