# Cobblemon Smartphone (UNOFFICIAL) — Fabric 1.20.1

A community backport of [Cobblemon Smartphone](https://modrinth.com/mod/cobblemon-smartphone) for Minecraft 1.20.1 on Fabric. This port is maintained by JustHari01 and is not affiliated with or endorsed by the upstream authors, Cobblemon, Mojang, or Microsoft.

## Compatibility

- Minecraft 1.20.1
- Fabric Loader 0.16.10 or newer
- Fabric API and Fabric Language Kotlin
- Cobblemon 1.5.2 or newer for Minecraft 1.20.1
- Java 17 or newer

Optional integrations are available for selected Cobblemon addons and utility mods. Check each release's file metadata and the in-game mod list for the exact tested set.

## Port notes

The source targets a newer Minecraft/Cobblemon API, so this backport adapts registry, item data, recipe, tag, rendering, and network APIs for 1.20.1. The newer Cobblemon Pokédex/scanner hooks are not available in the target API; the port uses a persistent research journal fallback. Refined Storage integration is excluded from this 1.20.1 Fabric build. These differences mean this release does not claim full feature parity with the upstream 1.21.1 project.

## Verification

The port compiled and a dedicated Fabric development server reached its ready state with Cobblemon and the tested optional dependencies. Recipe resources loaded in that server check. The Minecraft client, GUI interactions, and a full play session have not been verified yet.

## Build

On Windows, run gradlew.bat :fabric:build. The release JAR is written under fabric/build/libs/.

## Source and attribution

- Port source: [JustHari01/Cobblemon-Smartphone-1.20.1-Fabric-Port](https://github.com/JustHari01/Cobblemon-Smartphone-1.20.1-Fabric-Port)
- Upstream source: [RapidMesck/cobblemon_smartphone_main](https://github.com/RapidMesck/cobblemon_smartphone_main)
- Upstream project: [Modrinth](https://modrinth.com/mod/cobblemon-smartphone)
- License: MIT; see [LICENSE](LICENSE). Upstream copyright and license terms are retained.

AI assistance was used to adapt the source code and compatibility layers for the Minecraft 1.20.1 backport. The icon and other retained upstream assets are original upstream assets, not AI-generated.