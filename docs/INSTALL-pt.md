# NeoBridge — como por mods NeoForge e Forge no Fabric

O NeoBridge e um mod de Fabric que carrega mods **NeoForge** e **Forge** numa instalacao
Fabric, traduzindo as APIs deles para Fabric no arranque. Ficas com uma so instancia Fabric a
correr mods dos tres loaders ao mesmo tempo.

## Requisitos

| | |
|---|---|
| Minecraft | [1.21.1](https://github.com/pedrolena75-sketch/neobridge/releases/latest) · [1.21.4](https://github.com/pedrolena75-sketch/neobridge/releases/tag/v0.7.21%2B1.21.4) (versão de teste) |
| Loader | Fabric Loader 0.16.0 ou mais recente |
| Obrigatorio | Fabric API |
| Java | 21 ou mais recente |

Funciona no cliente e no servidor.

## 1. Instalar o NeoBridge

1. Instala o **Fabric Loader** para a tua versão do Minecraft (fabricmc.net/use).
2. Poe a **Fabric API** na pasta `mods/`.
3. Poe o **jar do NeoBridge** (`neobridge-0.7.7.jar` ou mais recente) na pasta `mods/`.
4. Abre o jogo uma vez. O NeoBridge cria as pastas de que precisa e, se faltar alguma coisa,
   fecha com a razao escrita no log.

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

Nao precisas de acertar sempre. O NeoBridge decide o que e cada jar pelo conteudo, por isso um
jar Forge posto em `neoforge-mods/` na mesma funciona — as duas pastas existem so para
arrumacao.

### Por tudo em `mods/` tambem resulta

Um jar NeoForge ou Forge posto em `mods/`, ao lado dos mods Fabric, tambem e apanhado. O Fabric
Loader ignora-o (so avisa no log que o jar nao e dele) e o NeoBridge trata dele a partir dai. E
o caminho mais simples se o teu launcher so gere uma pasta.

Uma excecao: um jar que tenha `fabric.mod.json` la dentro e **multiloader**. Esse e do Fabric
Loader e o NeoBridge nao lhe toca.

### Se o mesmo mod estiver em mais do que uma pasta

A ordem e `neoforge-mods/` → `forge-mods/` → `mods/`. Fica a primeira copia de cada id de mod,
ou seja, um mod em `neoforge-mods/` ganha ao mesmo mod que esteja em `mods/`.

## 3. Arrancar

Abre o jogo como sempre. No primeiro arranque com mods novos o NeoBridge traduz e guarda cada
jar em cache, por isso demora mais; nos arranques seguintes reaproveita o `.neobridge/` e e
rapido.

Os mods que nao consegue carregar nao desaparecem em silencio — o NeoBridge lista-os no log com
a razao (versao de Minecraft errada, uma API do NeoForge que ainda nao implementa, um jar de
instalador em vez de um mod, e por ai).

## Resolver problemas

**O jogo fecha no arranque.** Abre `logs/latest.log` e procura por `NeoBridge`. A razao esta
escrita la.

**Falta um mod dentro do jogo.** Procura o nome do ficheiro no log. O NeoBridge escreve porque
e que o deixou de fora.

**Mudaste os mods e algo esta estranho.** Apaga a pasta `.neobridge/` e abre o jogo outra vez
para refazer a cache de raiz.

**Reportar um problema.** Junta o `logs/latest.log` e a lista dos ficheiros que tens em `mods/`,
`neoforge-mods/` e `forge-mods/`.
