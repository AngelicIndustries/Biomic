# Biomic block model audit

Compared selected ported plants, marine blocks and sculk against their source models on 2026-12-27.
The comparison covers sprite selection, geometry, placement and how the images map onto faces (UVs).
Biomic now handles the differences below in the renderer or during generation.
See [the source revisions and licences](../THIRD_PARTY_NOTICES.md) for the marine ports.

## Sea palm

`biomic:port_algae` metadata 3 used the frond texture on two crossed planes. Both original sprites
were already present and upright. `BlockAquaticPlant` now registers the top sprite too.
`AquaticPlantRenderer.renderSeaPalm` uses its center for the crown and its edge for the stem.
The four hanging sides use the original frond sprite. The north side has a different crop.
In sixteenths of a block the crown spans (2,2,2) to (14,13,14) and the stem spans (7,0,7) to (9,8,9).
Compare [TFC's sea palm model](https://github.com/TerraFirmaCraft/TerraFirmaCraft/blob/502726a0af751dc6bbd9482d67d764e22d33ea12/src/main/resources/assets/tfc/models/block/plant/sea_palm.json).
Existing blocks retain their IDs, metadata, water and support rules. The inventory and world use the same geometry.

## Marine blocks

| Block | Current behavior |
| --- | --- |
| Turtle, manatee, fern and sickle seagrass | Ten states share the four upright planes at X and Z of 4 and 12 pixels. Each state keeps its species and age sprite. |
| Barnacles | Each solid support receives the backing, front and two raised layers. A six-face mask derived from neighbors lets old metadata work without a save conversion. |
| Gutweed | Biome grass tint in the world and default grass tint in inventory. The two rescaled planes use +/-22.5 degrees and four possible headings. |
| Driftwood | All 42 nonzero element rotations are applied before grounding each model. Shape and yaw use different bits of the position hash, permitting all 24 combinations. |
| Sargassum and red algae | New patches occupy the exposed source cell and can be placed by right-clicking the water surface. Older submerged plants sit flat on their original floor. No column scanning or save migration is needed. |
| Sea urchin | Each spike side is emitted once. Zero-area edges are skipped. |

## Native blocks on 1.7.10

`NativeMarineBlocks` checks the registry after mod initialization. `MarineLayer` chooses a native block
when placing new terrain decorations. The Biomic blocks remain registered, and existing saves retain
their original block IDs and metadata. Pack ecology overrides still take precedence over default slots.

| Port | Native registry name | Conditions |
| --- | --- | --- |
| Pink, orange, blue, purple, yellow, red and white corals | `Mariculture:plant_static` | Metadata 2, 8, 4, 9, 7, 3 and 12 respectively. The floor must pass Mariculture's support check. |
| Oyster | `Mariculture:water` | Metadata 0. Requires vanilla still water above or the native block drops itself. |
| Coral sand | `tropicraft:tile.mineralSand` | Metadata 0 in reefs and lagoons. |
| Matted seagrass underside | `tropicraft:tile.purifiedSand` | Uses the native bottom texture when present. The matted block itself is a Biomic port. |

Tropicraft 6.0.5 supplies the shells as items. TerraFirmaCraft 0.79.30.925's seagrass replaces a substrate
and stores it in a tile entity. Neither provides a matching placeable block for these ports.
The pack's existing BoP and Plant Mega Pack overrides are independent of these mappings.

## Other models

| Family | Changes |
| --- | --- |
| Coral fans and sea pickles | Corrected floor and wall blade orientation, added the recessed pickle cap and matched the tentacle UVs and rotations. |
| Dripleaves, spore blossoms and hanging propagules | Corrected stem width, face rotations, leaf crops and cap textures. |
| Sculk | Each side has its own UV mapping. Shrieker interior surfaces keep the original offsets. |
| Crossed plants | The back of each kelp, seagrass, vanilla coral, Mariculture coral and ping-pong sponge plane uses its own left edge. |
| Cave lichens | Cobblestone lichen selects by support face. Sunburst and reindeer lichen have raised layers. Ceiling reindeer lichen has hanging curtains. |
| Regions Unexplored | Duskmelons use their saved age. Dusktraps have open and closed sprites. Both have tilted leaves. Smouldering grass animates. Barley tops have three variants and cobalt roots have two. |
| Gardens of the Dead | Soul spores, glowing soul spores and tall blistercrowns have mirrored variants. Both halves of a tall plant use the same seed. |

The five extra lichen sprites and nine Regions Unexplored sprites are new artwork for Biomic.
The latter live under `textures/blocks/ru_variants` so the imported art remains unchanged.

## Checks and intentional adaptations

- TFC `502726a0` matched on the two palm sprites, 26 other decoded sprites and 12 groundcover element arrays.
  Matching model data does not guarantee the renderer applies every transform.
- Tropicraft `5deb0e2b` and Mariculture `363de5c3` matched on 21 full sprites and two first frames.
  Static animation frames and the custom oyster are documented adaptations. Tropicraft shells use extruded
  item sprites. Matted seagrass falls back to vanilla sand underneath.
- Minecraft 1.20.4 supplied the vanilla model references. Wet mangrove roots use Et Futurum's renderer.
- Alex's Caves `4718f428` covered 60 state and variant cases and 23 texture hashes.
  Mussels, tube worms, vents and anemones matched the checked models.
- Regions Unexplored `f5dfe4e` matched on 405 PNGs and seven animation metadata files.
  Giant and flowering lily pads and cattail halves matched the inspected geometry or sprite selection.
- Gardens of the Dead `a2fc815a` matched on 16 textures and all three Whistlecane models.
