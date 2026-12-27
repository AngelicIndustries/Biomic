package industries.angelic.biomic.content.block;

import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.profiler.Profiler;
import net.minecraft.world.WorldServer;

import org.junit.Test;

import industries.angelic.biomic.content.BiomicDripleafBlocks;

public class SmallDripleafPairTest {

    /** A one-column world: cells by y, everything else air. No neighbor updates. */
    private static final class ColumnWorld extends WorldServer {

        Map<Integer, Block> blocks;
        Map<Integer, Integer> metadata;

        private ColumnWorld() {
            super(null, null, "unused", 0, null, new Profiler());
        }

        @Override
        public Block getBlock(int x, int y, int z) {
            return blocks.getOrDefault(y, AIR);
        }

        @Override
        public int getBlockMetadata(int x, int y, int z) {
            return metadata.getOrDefault(y, 0);
        }

        @Override
        public boolean setBlock(int x, int y, int z, Block block, int meta, int flags) {
            blocks.put(y, block);
            metadata.put(y, meta);
            return true;
        }

        @Override
        public boolean setBlockToAir(int x, int y, int z) {
            return setBlock(x, y, z, AIR, 0, 3);
        }

        @Override
        public int getHeight() {
            return 256;
        }

        @Override
        public void notifyBlockChange(int x, int y, int z, Block block) {}
    }

    private static final BlockSmallDripleaf DRY = BiomicDripleafBlocks.SMALL_DRIPLEAF;
    private static final BlockSmallDripleaf WET = BiomicDripleafBlocks.WET_SMALL_DRIPLEAF;

    // Vanilla's registry needs FML's loader, so plain blocks stand in for air, dirt, stone, water and lava.
    private static final Block AIR = new Block(Material.air) {

        @Override
        public boolean isOpaqueCube() {
            return false;
        }
    };
    private static final Block DIRT = new Block(Material.ground) {};
    private static final Block STONE = new Block(Material.rock) {};
    private static final Block WATER = new Block(Material.water) {};
    private static final Block LAVA = new Block(Material.lava) {};

    private static ColumnWorld world() throws Exception {
        var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        var world = (ColumnWorld) ((sun.misc.Unsafe) field.get(null)).allocateInstance(ColumnWorld.class);
        world.blocks = new HashMap<>();
        world.metadata = new HashMap<>();
        world.blocks.put(63, DIRT);
        return world;
    }

    @Test
    public void aStemWithoutItsCrownCannotStay() throws Exception {
        var world = world();
        world.setBlock(0, 64, 0, DRY, 1, 3);
        assertFalse(DRY.canBlockStay(world, 0, 64, 0));
        world.setBlock(0, 65, 0, DRY, 3 | BlockSmallDripleaf.UPPER_BIT, 3);
        assertTrue("two dry halves may differ in facing", DRY.canBlockStay(world, 0, 64, 0));
        world.setBlock(0, 65, 0, WET, 3 | BlockSmallDripleaf.UPPER_BIT, 3);
        assertFalse("a mixed pair must agree on facing", DRY.canBlockStay(world, 0, 64, 0));
        world.setBlock(0, 65, 0, WET, 1 | BlockSmallDripleaf.UPPER_BIT, 3);
        assertTrue(DRY.canBlockStay(world, 0, 64, 0));
        world.setBlock(0, 65, 0, DRY, 1, 3);
        assertFalse("a lower half above is no crown", DRY.canBlockStay(world, 0, 64, 0));
    }

    @Test
    public void theItemNeedsAFloorAndRoomForTheCrown() throws Exception {
        var world = world();
        assertTrue(DRY.canPlaceBlockAt(world, 0, 64, 0));
        world.setBlock(0, 65, 0, WATER, 0, 3);
        assertTrue(DRY.canPlaceBlockAt(world, 0, 64, 0));
        world.setBlock(0, 65, 0, LAVA, 0, 3);
        assertFalse(DRY.canPlaceBlockAt(world, 0, 64, 0));
        world.setBlock(0, 65, 0, STONE, 0, 3);
        assertFalse(DRY.canPlaceBlockAt(world, 0, 64, 0));
        world.setBlock(0, 65, 0, AIR, 0, 3);
        world.setBlock(0, 63, 0, AIR, 0, 3);
        assertFalse(DRY.canPlaceBlockAt(world, 0, 64, 0));
        assertFalse(DRY.canPlaceBlockAt(world(), 0, 255, 0));
    }

    @Test
    public void placingPutsDownBothHalvesWithOneFacing() throws Exception {
        var world = world();
        assertTrue(BlockSmallDripleaf.placePair(world, 0, 64, 0, 2));
        assertSame(DRY, world.getBlock(0, 64, 0));
        assertEquals(2, world.getBlockMetadata(0, 64, 0));
        assertSame(DRY, world.getBlock(0, 65, 0));
        assertEquals(2 | BlockSmallDripleaf.UPPER_BIT, world.getBlockMetadata(0, 65, 0));
        assertTrue(DRY.canBlockStay(world, 0, 64, 0));
        assertTrue(DRY.canBlockStay(world, 0, 65, 0));

    }
}
