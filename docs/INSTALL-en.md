# NeoBridge — how to install NeoForge and Forge mods on Fabric

NeoBridge is a Fabric mod that loads **NeoForge** and **Forge** mods on a Fabric install,
translating their APIs to Fabric at load time. You keep one Fabric instance and run mods
from all three loaders side by side.

## Requirements

| | |
|---|---|
| Minecraft | 1.21.4 |
| Loader | Fabric Loader 0.16.0 or newer |
| Required | Fabric API |
| Java | 21 or newer |

Works on client and server.

## 1. Install NeoBridge

1. Install **Fabric Loader** for 1.21.4 (fabricmc.net/use).
2. Drop **Fabric API** into `mods/`.
3. Drop the **NeoBridge jar** (`neobridge-0.7.7.jar` or newer) into `mods/`.
4. Launch the game once. NeoBridge creates the folders it needs and then closes down
   cleanly if anything is missing — read the log if it does.

## 2. Where to put the mods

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

You do not have to sort them perfectly. NeoBridge decides what a jar actually is by reading
its contents, so a Forge jar put in `neoforge-mods/` still works — the two folders are there
to keep things tidy.

### Dropping everything in `mods/` also works

A NeoForge or Forge jar placed in `mods/` next to your Fabric mods is picked up too. Fabric
Loader ignores it (it only logs that the jar is not a Fabric mod) and NeoBridge takes it from
there. This is the easiest route if your launcher only manages one folder.

One exception: a jar in `mods/` that contains a `fabric.mod.json` belongs to Fabric Loader, and
NeoBridge leaves it alone. To run the NeoForge or Forge side of a **multiloader** jar, put it in
`neoforge-mods/` or `forge-mods/`, and not in `mods/` as well.

### If the same mod is in more than one folder

The order is `neoforge-mods/` → `forge-mods/` → `mods/`. The first copy of a mod id wins, so
a mod in `neoforge-mods/` beats the same mod sitting in `mods/`.

## 3. Launch

Start the game normally. On the first launch with a new set of mods NeoBridge patches and
caches each jar, so it takes longer; later launches reuse `.neobridge/` and are fast.

Mods that cannot be loaded are not silently dropped — NeoBridge lists them in the log with the
reason (wrong Minecraft version, a NeoForge API it does not implement yet, an installer jar
instead of a mod, and so on).

## Troubleshooting

**The game closes on startup.** Open `logs/latest.log` and search for `NeoBridge`. The reason
is printed there.

**A mod is missing in game.** Search the log for the mod's file name. NeoBridge prints why it
was left out.

**Changed mods and something is odd.** Delete the `.neobridge/` folder and launch again to
rebuild the cache from scratch.

**Reporting a problem.** Attach `logs/latest.log` and the list of files in `mods/`,
`neoforge-mods/` and `forge-mods/`.
