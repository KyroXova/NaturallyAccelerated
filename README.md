<p align="center">
  <img src="assets/icon.png" width="180" alt="NaturallyAccelerated island logo">
</p>

# NaturallyAccelerated

NaturallyAccelerated is a Minecraft performance mod for large modpacks. The project targets Minecraft 1.21.1 on NeoForge and Minecraft 1.20.1 on Forge.

## Development

Build both loader jars and run the engine tests with `./gradlew build`. Use JDK 21 to run Gradle and make JDK 17 available as a toolchain. The loader jars are written to each module's `build/libs` directory.

## Client options

Add `-Dnaturallyaccelerated.shareVariantLocations=true` to the client JVM arguments to opt in to sharing equal immutable model identifiers in blockstate variants. Leave it disabled when testing another optimizer that modifies variant loading. Add `-Dnaturallyaccelerated.diagnostics=true` to log lookup and replacement counts after each completed bake. Each replacement counts one reference substitution.

Add `-Dnaturallyaccelerated.shareTextureAliases=true` to share repeated texture aliases in block model JSON. Each optimization requires its own flag and attaches its parser hook only when enabled.

Add `-Dnaturallyaccelerated.compactTransitions=true` to share a transition index across eligible blockstates in one definition. Small definitions, unsupported property types, and incomplete state sets use the original transition storage. The hook stays off when FerriteCore is present.

## Roadmap

- Measure model bake time and retained allocations across startup and resource reload before enabling compaction by default.
- Profile immutable blockstate and texture metadata for safe sharing opportunities.
- Validate resource fingerprints and reload invalidation before caching preparation across reloads.
- Use heap dumps and runtime profiles to select leak fixes and repeated work to remove.

Original project code is [All Rights Reserved](LICENSE). See [artwork credits](assets/CREDITS.md).

Listings pending on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/naturally-accelerated) and [Modrinth](https://modrinth.com/project/naturally-accelerated).
