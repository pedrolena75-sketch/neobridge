# NeoBridge

**Run NeoForge and Forge mods on Fabric.**

NeoBridge is a Fabric mod that loads **NeoForge** and **Forge** mods on a Fabric install, translating their APIs to Fabric as the game starts. You keep a single Fabric instance and run mods from all three loaders side by side.

*(Versao portuguesa mais abaixo.)*

---

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | Fabric Loader 0.16.0 or newer |
| Required | Fabric API |
| Java | 21 or newer |

Works on both client and server.

## 1. Install NeoBridge

1. Install **Fabric Loader** for 1.21.1.
2. Drop **Fabric API** into `mods/`.
3. Drop **NeoBridge** into `mods/`.
4. Launch the game once, so NeoBridge can create the folders it needs.

## 2. Where the mods go

After the first launch your instance folder has two new folders:

```
.minecraft/
├─ mods/            <- Fabric mods (and NeoBridge itself)
├─ neoforge-mods/   <- NeoForge mods
├─ forge-mods/      <- Forge mods
└─ .neobridge/      <- cache, do not touch
```

- **NeoForge mod** → `neoforge-mods/`
- **Forge mod** → `forge-mods/`
- **Fabric mod** → `mods/`

You do not have to sort them perfectly. NeoBridge works out what a jar actually is by reading its contents, so a Forge jar placed in `neoforge-mods/` still loads. The two folders are there to keep things tidy.

### Dropping everything into `mods/` works too

A NeoForge or Forge jar placed in `mods/` next to your Fabric mods is picked up as well. Fabric Loader ignores it (it only logs that the jar is not a Fabric mod) and NeoBridge takes it from there. This is the simplest route if your launcher only manages one folder.

One exception: a jar containing a `fabric.mod.json` is a **multiloader** jar. Fabric Loader owns that one, and NeoBridge leaves it alone.

### If the same mod sits in more than one folder

The order is `neoforge-mods/` → `forge-mods/` → `mods/`. The first copy of a given mod id wins, so a mod in `neoforge-mods/` beats the same mod in `mods/`.

## 3. Launch

Start the game as usual. The first launch with a new set of mods is slower, because NeoBridge translates and caches every jar; later launches reuse `.neobridge/` and are fast.

Mods that cannot be loaded are never dropped silently. NeoBridge lists them in the log with the reason: wrong Minecraft version, a NeoForge API it does not implement yet, an installer jar instead of a mod, and so on.

## Troubleshooting

- **The game closes on startup.** Open `logs/latest.log` and search for `NeoBridge`; the reason is printed there.
- **A mod is missing in game.** Search the log for the mod's file name. NeoBridge prints why it was left out.
- **Changed mods and something is off.** Delete the `.neobridge/` folder and launch again to rebuild the cache.
- **Reporting a problem.** Attach `logs/latest.log` and the list of files in `mods/`, `neoforge-mods/` and `forge-mods/`.

---

# NeoBridge (portugues)

**Corre mods NeoForge e Forge no Fabric.**

O NeoBridge e um mod de Fabric que carrega mods **NeoForge** e **Forge** numa instalacao Fabric, traduzindo as APIs deles para Fabric no arranque. Ficas com uma so instancia Fabric a correr mods dos tres loaders ao mesmo tempo.

## Requisitos

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | Fabric Loader 0.16.0 ou mais recente |
| Obrigatorio | Fabric API |
| Java | 21 ou mais recente |

Funciona no cliente e no servidor.

## 1. Instalar o NeoBridge

1. Instala o **Fabric Loader** para 1.21.1.
2. Poe a **Fabric API** na pasta `mods/`.
3. Poe o **NeoBridge** na pasta `mods/`.
4. Abre o jogo uma vez, para o NeoBridge criar as pastas de que precisa.

## 2. Onde por os mods

Depois do primeiro arranque a pasta da instancia tem duas pastas novas:

```
.minecraft/
├─ mods/            <- mods Fabric (e o proprio NeoBridge)
├─ neoforge-mods/   <- mods NeoForge
├─ forge-mods/      <- mods Forge
└─ .neobridge/      <- cache, nao mexer
```

- **Mod NeoForge** → `neoforge-mods/`
- **Mod Forge** → `forge-mods/`
- **Mod Fabric** → `mods/`

Nao precisas de acertar sempre. O NeoBridge percebe o que e cada jar pelo conteudo, por isso um jar Forge posto em `neoforge-mods/` na mesma carrega. As duas pastas existem so para arrumacao.

### Por tudo em `mods/` tambem resulta

Um jar NeoForge ou Forge posto em `mods/`, ao lado dos mods Fabric, tambem e apanhado. O Fabric Loader ignora-o (so avisa no log que o jar nao e dele) e o NeoBridge trata dele a partir dai. E o caminho mais simples se o teu launcher so gere uma pasta.

Uma excecao: um jar que tenha `fabric.mod.json` la dentro e **multiloader**. Esse e do Fabric Loader, e o NeoBridge nao lhe toca.

### Se o mesmo mod estiver em mais do que uma pasta

A ordem e `neoforge-mods/` → `forge-mods/` → `mods/`. Fica a primeira copia de cada id de mod, ou seja, um mod em `neoforge-mods/` ganha ao mesmo mod que esteja em `mods/`.

## 3. Arrancar

Abre o jogo como sempre. O primeiro arranque com mods novos demora mais, porque o NeoBridge traduz e guarda cada jar em cache; nos arranques seguintes reaproveita o `.neobridge/` e e rapido.

Os mods que nao consegue carregar nunca desaparecem em silencio. O NeoBridge lista-os no log com a razao: versao de Minecraft errada, uma API do NeoForge que ainda nao implementa, um jar de instalador em vez de um mod, e por ai.

## Resolver problemas

- **O jogo fecha no arranque.** Abre `logs/latest.log` e procura por `NeoBridge`; a razao esta escrita la.
- **Falta um mod dentro do jogo.** Procura o nome do ficheiro no log. O NeoBridge escreve porque e que o deixou de fora.
- **Mudaste os mods e algo esta estranho.** Apaga a pasta `.neobridge/` e abre o jogo outra vez para refazer a cache.
- **Reportar um problema.** Junta o `logs/latest.log` e a lista dos ficheiros que tens em `mods/`, `neoforge-mods/` e `forge-mods/`.

## License / Licenca

NeoBridge's own code is MIT. It carries code from NeoForge and Minecraft Forge under the LGPL-2.1; the full source is in the `-sources.zip` published with each version. Not affiliated with NeoForged or Minecraft Forge.

O codigo proprio do NeoBridge e MIT. Leva codigo do NeoForge e do Minecraft Forge com licenca LGPL-2.1; as fontes completas estao no `-sources.zip` publicado com cada versao. Sem ligacao ao NeoForged nem ao Minecraft Forge.
