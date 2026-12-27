# Distant Horizons terrain previews

Biomic generates distant terrain directly for 512-high Biomic overworlds with GTNH Distant Horizons
3.4.1.1. Distant Horizons is optional. Other versions keep their normal generator. Adventura Arcana
Core is not required.

To enable distant generation, set `generatorPlan = "CHUNKS_ONLY"` and `chunkGeneratorMode = "FEATURES"`
under `[common.worldGenerator]` in `config/DistantHorizons.toml`. With distant generation disabled,
DH only records chunks you visit.

Direct previews are on by default. To use DH's normal generator instead, set
`B:directDistantTerrain=false` under `performance` in `config/biomic.cfg` and reopen the world.

DH still controls the distance, work queue and database. For a new detail-zero section, Biomic samples
16 terrain chunks on DH's executor. This avoids asking the server to load or populate those chunks. DH
retains its normal path for other worlds, pre-existing-only requests, other detail levels and generators
provided by other mods.

## What the preview shows

Biomic supplies the saved terrain projection, native marshes, abyssal trenches and floating islands. It
samples the surface biome at the center of each four-block square. Each column becomes contiguous spans
from Y 512 down to zero, including air above the terrain and below islands. The adapter estimates vertical
skylight and lava emission and substitutes stone for unregistered palette entries. The island mask
identifies the open air between each island and the ground or sea. The preview treats this gap as
open sky so it won't draw a stationary shadow underneath the shader's directional shadows.
Existing cached previews keep their previous lighting until replaced.

Cave expansion, village shaping, habitat skins, structures, trees, block edits and full lighting come from
real chunks as the player explores. The preview uses the seed and does not inspect region files. In a
previously explored world with a missing DH cache, edits can be invisible at a distance until revisited.

## Integration points

GTNH disables the rough surface generator in `AbstractModInitializer` and `WorldGenPlanConfigEventHandler`.
`WrapperFactory.createRoughGenerator` returns null. The patch leaves those global settings alone.

* `MixinDhWorldGenerator` intercepts the built-in generator's `generateLod` call. The first two coordinates
  are the minimum chunk X and Z. The caller owns the supplied 64 by 64 data source. Each worker writes one
  section and checks for shutdown between chunks.
* `BiomicLod` calls `ChunkProviderBiomicTall.sampleDistantTerrain` directly. DH packs the supplied
  column list immediately. The adapter clears the initial empty flag after filling every column.
* `MixinGeneratedFullDataSourceProvider` accepts SURFACE for this overworld. Otherwise CHUNKS_ONLY keeps
  asking for FEATURES. Real chunk updates still have a higher generation step and can replace previews.
* `MixinFullDataUpdaterV2` wraps DH's skylight bake while the section is locked. DH clears sky values
  and propagates light from the edges, which leaves the middle of wide islands dark even far below
  them. The mixin remembers the fully lit interior air spans in SURFACE columns and restores skylight
  15 on the gap and the surface below. DH still lights real chunks, caves and the water below the
  surface. The patch leaves block light and Supernova's lighting data alone.

## Checks

For the island lighting check, use a fresh DDtest copy at (16140.5, 304, 900.5) with yaw 255,
pitch 12, clear weather and time 6000. The shore and water below the islands should have no fixed
dark circles. With Angelica 2.2.56 and Supernova 0.1.3 this passed with shaders off, BSL 10.1.8
and Complementary Unbound and Reimagined r5.10.1. Unbound with Euphoria Patches 1.11.7 showed
no circles but had a gray band at the horizon. In 143 matching preview sections, 24,942
interior columns changed only in the skylight of the gap and the surface below it.

In a disposable DDtest copy, the first successful run saved 203 complete preview sections around the teleport.
169 had no corresponding Minecraft chunks on disk. The 780,332 interior columns decoded from the main
section blobs each covered 512 layers. This check excludes the one-column border on each edge.

After reopening the save and visiting section (245, 7), all 4,096 generation steps advanced from
SURFACE to FEATURES. A glowstone block placed at (15714, 301, 483) appeared at that exact position in
the decoded DH data and remained there after another restart. The final daylight run produced 478
sections. At shutdown, 447 contained only preview data and had no Minecraft chunk slots on disk. The
other 31 contained some or all real chunk data. Recheck this behavior on DH upgrades.

Of 1,697 CPU samples containing `BiomicLod.generate`, 1,666 included terrain sampling and 1,504
included `OrigenSurfaceRuntime.createUncachedAuthoredChunk`. The next profiling target is the cost of
sampling Origen for a distant surface. Throughput and impact on nearby generation need matched workloads.
