package industries.angelic.biomic.compat.distanthorizons;

import java.util.ArrayList;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.api.objects.data.DhApiTerrainDataPoint;
import com.seibel.distanthorizons.api.objects.data.IDhApiFullDataSource;
import com.seibel.distanthorizons.common.wrappers.block.BiomeWrapper;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper;
import com.seibel.distanthorizons.common.wrappers.world.ServerLevelWrapper;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.util.FullDataPointUtil;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;

import industries.angelic.biomic.Biomic;
import industries.angelic.biomic.config.PerformanceConfig;
import industries.angelic.biomic.world.ChunkProviderBiomic;
import industries.angelic.biomic.world.ChunkProviderBiomicTall;
import industries.angelic.biomic.world.terrain.BiomicTerrainSampler;

/** One per DH generator. Each request writes only its own DH buffer, on DH's executor. */
public final class BiomicLod {

    private static final int ISLAND_SKY = 15;
    private final ILevelWrapper level;
    private final ChunkProviderBiomicTall terrain;
    private final BlockStateWrapper[] palette;
    private final AtomicInteger completed = new AtomicInteger();
    private volatile boolean closed;

    public static ChunkProviderBiomicTall provider(ILevelWrapper level) {
        if (!PerformanceConfig.directDistantTerrain || !(level instanceof ServerLevelWrapper server)) return null;
        WorldServer world = server.getLevel();
        if (world.provider.dimensionId != 0 || world.theChunkProviderServer == null) return null;
        return world.theChunkProviderServer.currentChunkProvider instanceof ChunkProviderBiomicTall tall ? tall : null;
    }

    public BiomicLod(ILevelWrapper level, ChunkProviderBiomicTall terrain) {
        this.level = level;
        this.terrain = terrain;
        byte[] ids = new byte[BiomicTerrainSampler.MAX_MATERIAL + 1];
        for (int i = 0; i < ids.length; i++) ids[i] = (byte) i;
        Block[] blocks = ChunkProviderBiomic.resolveBlocks(ids);
        byte[] meta = ChunkProviderBiomic.resolveMetadata(ids);
        palette = new BlockStateWrapper[ids.length];
        palette[BiomicTerrainSampler.AIR] = BlockStateWrapper.AIR;
        for (int i = 1; i < ids.length; i++) {
            // Some optional palette entries point at blocks without an FML name. DH cannot serialize those.
            if (blocks[i] == null || Block.blockRegistry.getNameForObject(blocks[i]) == null) {
                Biomic.LOG.debug("Using stone for unregistered Biomic preview material {}", i);
                palette[i] = BlockStateWrapper.fromBlockState(Blocks.stone, 0, level);
            } else palette[i] = BlockStateWrapper.fromBlockState(blocks[i], meta[i] & 15, level);
        }
    }

    public void generate(int minChunkX, int minChunkZ, IDhApiFullDataSource output) {
        int width = output.getWidthInDataColumns();
        if (width != 64) throw new IllegalArgumentException("Expected a 64-column DH section");
        BiomeGenBase[] biomes = new BiomeGenBase[16];
        BiomeWrapper[] wrappers = new BiomeWrapper[16];
        Column column = new Column();
        int[] islandBottom = new int[256];
        for (int dx = 0; dx < 4; dx++) for (int dz = 0; dz < 4; dz++) {
            checkOpen();
            byte[] chunk = terrain.sampleDistantTerrain(minChunkX + dx, minChunkZ + dz, biomes, islandBottom);
            checkOpen();
            for (int i = 0; i < 16; i++) wrappers[i] = BiomeWrapper.getBiomeWrapper(biomes[i], level);
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
                column.points.clear();
                column.sky = 15;
                column.islandBottom = islandBottom[x * 16 + z];
                column.biome = wrappers[(x >> 2) * 4 + (z >> 2)];
                PreviewColumn.write(chunk, x, z, column);
                // FullDataSourceV2 packs the list immediately. A later real chunk has a higher generation step.
                output
                    .setApiDataPointColumn(dx * 16 + x, dz * 16 + z, EDhApiWorldGenerationStep.SURFACE, column.points);
            }
        }
        // In GTNH 3.4.1.1 the API column setter leaves the createEmpty flag intact.
        if (output instanceof FullDataSourceV2 full) full.isEmpty = false;
        if (completed.incrementAndGet() == 1)
            Biomic.LOG.info("Built first direct Biomic LOD at chunk {}, {}", minChunkX, minChunkZ);
    }

    // Biomic marks the air below each island as open sky. Remember its span across DH's sky bake,
    // including when newly visited chunks trigger a second bake of a partly explored section.
    public static short[] islandGaps(FullDataSourceV2 section) {
        short[] gaps = null;
        for (int i = 0; i < section.dataPoints.length; i++) {
            if (section.columnGenerationSteps.getByte(i) != EDhApiWorldGenerationStep.SURFACE.value) continue;
            var column = section.dataPoints[i];
            if (column == null) continue;
            // A gap must have at least open sky and one solid span above it.
            for (int j = 2; j + 1 < column.size(); j++) {
                long point = column.getLong(j);
                if (FullDataPointUtil.getSkyLight(point) != ISLAND_SKY) continue;
                if (!section.mapping.getBlockStateWrapper(FullDataPointUtil.getId(point))
                    .isAir()) continue;
                if (gaps == null) gaps = new short[section.dataPoints.length];
                gaps[i] = (short) j;
                break;
            }
        }
        return gaps;
    }

    public static void restoreIslandLight(FullDataSourceV2 section, short[] gaps) {
        for (int i = 0; i < gaps.length; i++) {
            int gap = gaps[i];
            if (gap == 0) continue;
            var column = section.dataPoints[i];
            // DH stores incident skylight on both the gap and the land or water below it.
            for (int j = gap; j <= gap + 1; j++) {
                long point = column.getLong(j);
                column.set(j, FullDataPointUtil.setSkyLight(point, ISLAND_SKY));
            }
        }
    }

    private void checkOpen() {
        if (closed || Thread.currentThread()
            .isInterrupted() || provider(level) != terrain) throw new CancellationException("Biomic level closed");
    }

    public void close() {
        closed = true;
        Biomic.LOG.info("Built {} direct Biomic LOD sections", completed.get());
    }

    private final class Column implements PreviewColumn.Sink {

        private final ArrayList<DhApiTerrainDataPoint> points = new ArrayList<>(16);
        private BiomeWrapper biome;
        private int sky;
        private int islandBottom;

        @Override
        public void span(int material, int bottom, int top) {
            // A fixed shadow under a distant island would overlap the shader's directional shadows.
            if (material == BiomicTerrainSampler.AIR && top == islandBottom) sky = ISLAND_SKY;
            int light = material == BiomicTerrainSampler.LAVA ? 15 : 0;
            points.add(DhApiTerrainDataPoint.create((byte) 0, light, sky, bottom, top, palette[material], biome));
            if (material == BiomicTerrainSampler.WATER || material == BiomicTerrainSampler.ICE)
                sky = Math.max(0, sky - 3 * (top - bottom));
            else if (material != BiomicTerrainSampler.AIR) sky = 0;
        }
    }
}
