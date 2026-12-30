# NOTICE

NeoBridge is made of parts under different licenses. The full texts are in [`licenses/`](licenses/)
(inside the jar: `META-INF/licenses/`).

NeoBridge is an independent project. It is not made, endorsed or supported by NeoForged, Minecraft Forge, FabricMC or
Mojang.

## NeoBridge's own code: MIT

`dev/neobridge/**`, `cpw/**`, `net/minecrell/**` and `assets/neobridge/**`.
Copyright (c) 2026 NeoBridge contributors. See [LICENSE](LICENSE).

## NeoForge and Minecraft Forge: LGPL-2.1-only

`net/neoforged/**`, `assets/neoforge/**`, `data/neoforge/**` and `data/minecraft/**`.
In the jar the classes are under `dev/neobridge/nf/net/neoforged/**` and `META-INF/neobridge/shim-mojmap.jar`.

- Copyright (c) NeoForged and contributors: https://github.com/neoforged/NeoForge and
  https://github.com/neoforged/FancyModLoader (Minecraft 1.21.4)
- Copyright (c) Forge Development LLC and contributors: https://github.com/MinecraftForge/MinecraftForge

Most of these files are copies of the originals. The ones NeoBridge changed or rewrote say so at the top. In the jar,
all of these classes were also moved to another package at build time (see `build.gradle`). The same license applies to
the old copies kept in `api-morta-no-1.21.4/`, except the NeoBridge code that is there too.

`net/neoforged/neoforge/common/LenientUnboundedMapCodec.java` comes from Microsoft's DataFixerUpper:
Copyright (c) Microsoft Corporation, MIT license (same text as [LICENSE](LICENSE)).

You may change these files and build NeoBridge again. The complete source, with the build scripts, is published with each
jar as `neobridge-<version>-sources.zip`.

## Libraries inside the jar (`META-INF/jars/`), unmodified

| Library | License | Source |
|---|---|---|
| tiny-remapper 0.15.0 | LGPL-3.0 | https://github.com/FabricMC/tiny-remapper |
| Night Config 3.8.0 (core, toml) | LGPL-3.0 | https://github.com/TheElectronWill/night-config |
| mapping-io 0.9.2 | Apache-2.0 | https://github.com/FabricMC/mapping-io |
| JetBrains annotations 24.1.0 | Apache-2.0 | https://github.com/JetBrains/java-annotations |
| Maven Artifact 3.9.16 | Apache-2.0 | https://github.com/apache/maven |
| TypeTools 0.6.3 | Apache-2.0 | https://github.com/jhalterman/typetools |
| Nashorn 15.4 | GPL-2.0 with the Classpath Exception | https://github.com/openjdk/nashorn |

The LGPL-3.0 builds on the GPL-3.0, so both texts are included. Maven Artifact: Copyright 2001-2026 The Apache Software
Foundation. This product includes software developed at The Apache Software Foundation (http://www.apache.org/).
