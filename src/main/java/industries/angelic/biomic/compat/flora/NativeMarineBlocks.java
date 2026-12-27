package industries.angelic.biomic.compat.flora;

import java.util.function.BiFunction;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.biomic.content.BiomicLegacyStates.Resolved;
import industries.angelic.biomic.content.ports.PortBlocks;

/** Prefer the original 1.7.10 blocks at generation time. Existing Biomic states always remain registered. */
public final class NativeMarineBlocks {

    // Mariculture CoralMeta in PortBlocks.CORAL order. 0 and 1 belong to kelp.
    private static final int[] CORALS = { 2, 8, 4, 9, 7, 3, 12 };
    private static Bindings installed = new Bindings(null, null, null, null, null, null, null);

    private NativeMarineBlocks() {}

    public static void discoverInstalled() {
        installed = discover(GameRegistry::findBlock);
    }

    static Bindings discover(BiFunction<String, String, Block> registry) {
        return new Bindings(
            find(registry, "tropicraft", "tile.mineralSand"),
            find(registry, "tropicraft", "tile.purifiedSand"),
            find(registry, "Mariculture", "plant_static"),
            find(registry, "Mariculture", "water"),
            find(registry, "Mariculture", "sands"),
            find(registry, "Mariculture", "limestone"),
            find(registry, "Mariculture", "rocks"));
    }

    private static Block find(BiFunction<String, String, Block> registry, String mod, String name) {
        Block block = registry.apply(mod, name);
        if ((block == null || block == Blocks.air) && mod.equals("Mariculture"))
            block = registry.apply("mariculture", name);
        return block == Blocks.air ? null : block;
    }

    public static Block coralSand() {
        return installed.coralSand != null ? installed.coralSand : PortBlocks.CORAL_SAND;
    }

    public static Block purifiedSand() {
        return installed.purifiedSand != null ? installed.purifiedSand : Blocks.sand;
    }

    public static boolean isWaterPlant(Block block) {
        return block != null && block == installed.coral && block.getMaterial() == Material.water;
    }

    public static Resolved underwater(IBlockAccess world, int x, int y, int z, Block block, int meta) {
        return installed.underwater(world, x, y, z, block, meta);
    }

    record Bindings(Block coralSand, Block purifiedSand, Block coral, Block oyster, Block sands, Block limestone,
        Block rocks) {

        Resolved underwater(IBlockAccess world, int x, int y, int z, Block block, int meta) {
            if (block == PortBlocks.CORAL && coral != null
                && meta >= 0
                && meta < CORALS.length
                && supportsCoral(world.getBlock(x, y - 1, z), world.getBlockMetadata(x, y - 1, z)))
                return new Resolved(coral, CORALS[meta]);
            // BlockWater drops the oyster unless the cell above it is vanilla still water.
            if (block == PortBlocks.SEA_SHELL && meta == PortBlocks.OYSTER
                && oyster != null
                && world.getBlock(x, y + 1, z) == Blocks.water) return new Resolved(oyster, 0);
            return new Resolved(block, meta);
        }

        private boolean supportsCoral(Block floor, int metadata) {
            // BlockCoral.onNeighborBlockChange checks the support block's metadata, including gravel at 0.
            return floor != null && (floor == Blocks.sand || floor == Blocks.cobblestone
                || floor == Blocks.mossy_cobblestone
                || floor == Blocks.gravel && metadata <= 1
                || floor == sands
                || floor == limestone
                || floor == rocks && metadata == 0);
        }
    }
}
