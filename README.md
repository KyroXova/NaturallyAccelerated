<p align="center">
  <img src="assets/icon.png" width="180" alt="NaturallyAccelerated island logo">
</p>

<h1 align="center">NaturallyAccelerated</h1>

<p align="center">Less waiting. More playing.</p>

NaturallyAccelerated is a Minecraft performance project being developed to reduce startup time, memory pressure and gameplay stalls in large modpacks while preserving gameplay, save compatibility and mod behavior.

## Planned optimization engine

- **Block states:** compact redundant immutable data without changing registry identities.
- **Models and textures:** share equivalent assets, safely defer work, and release redundant allocations.
- **Memory:** bounded caches, lifecycle cleanup and targeted leak fixes.
- **Loading:** parallel preparation and fingerprinted caches with correct publication and invalidation.
- **Runtime:** reduce repeated work and allocation overhead in hot game and mod paths.
- **Compatibility:** detect overlapping optimizations, provide fallbacks, and measure changes before enabling them.

## Development status

Early development. Planned initial targets are Minecraft 1.21.1 NeoForge and 1.20.1 Forge, with Fabric considered after validation. There are no supported releases or performance claims yet.

Source licensing will be finalized before implementation is distributed. The logo is AI-generated concept artwork.

[Issues](https://github.com/KyroXova/NaturallyAccelerated/issues)

