package industries.angelic.biomic.compat.flora;

import static org.junit.Assert.*;

import java.lang.reflect.Proxy;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;

import org.junit.Test;

import industries.angelic.biomic.content.BiomicLegacyStates.Resolved;
import industries.angelic.biomic.content.block.BlockAquaticPlant;
import industries.angelic.biomic.content.ports.PortBlocks;

public class NativeMarineBlocksTest {

    private static IBlockAccess column(Block floor, int metadata, Block above) {
        return (IBlockAccess) Proxy.newProxyInstance(
            IBlockAccess.class.getClassLoader(),
            new Class<?>[] { IBlockAccess.class },
            (proxy, method, args) -> switch (method.getName()) {
            case "getBlock" -> (int) args[1] < 64 ? floor : (int) args[1] == 64 ? Blocks.water : above;
            case "isAirBlock" -> (int) args[1] == 65 && above == Blocks.air;
            case "getBlockMetadata" -> metadata;
            default -> throw new AssertionError(method);
            });
    }

    @Test
    public void optionalRegistryMapsEachSpeciesToItsSourceMetadataOnlyWithStableSupport() {
        Block coral = PortBlocks.ALGAE, sand = PortBlocks.MATTED_SEAGRASS, rock = PortBlocks.PIANGUAS_MUD;
        var blocks = Map
            .of("Mariculture:plant_static", coral, "Mariculture:rocks", rock, "tropicraft:tile.mineralSand", sand);
        var installed = NativeMarineBlocks.discover((mod, name) -> blocks.get(mod + ":" + name));
        assertSame(sand, installed.coralSand());
        int[] expected = { 2, 8, 4, 9, 7, 3, 12 };
        for (int meta = 0; meta < expected.length; meta++) {
            var live = installed.underwater(column(rock, 0, Blocks.water), 0, 64, 0, PortBlocks.CORAL, meta);
            assertEquals(new Resolved(coral, expected[meta]), live);
            assertEquals(
                new Resolved(PortBlocks.CORAL, meta),
                installed.underwater(column(rock, 1, Blocks.water), 0, 64, 0, PortBlocks.CORAL, meta));
        }
        var missing = NativeMarineBlocks.discover((mod, name) -> null);
        assertNull(missing.coralSand());
        assertEquals(
            new Resolved(PortBlocks.CORAL, 3),
            missing.underwater(column(rock, 0, Blocks.water), 0, 64, 0, PortBlocks.CORAL, 3));
    }

    @Test
    public void oysterRequiresItsOwnBindingAndWaterAbove() {
        Block oyster = PortBlocks.BARNACLES;
        var installed = NativeMarineBlocks
            .discover((mod, name) -> mod.equals("Mariculture") && name.equals("water") ? oyster : null);
        var deep = column(PortBlocks.CORAL_SAND, 0, Blocks.water);
        var shallow = column(PortBlocks.CORAL_SAND, 0, PortBlocks.CORAL_SAND);
        assertEquals(
            new Resolved(oyster, 0),
            installed.underwater(deep, 0, 64, 0, PortBlocks.SEA_SHELL, PortBlocks.OYSTER));
        assertEquals(
            new Resolved(PortBlocks.SEA_SHELL, PortBlocks.OYSTER),
            installed.underwater(shallow, 0, 64, 0, PortBlocks.SEA_SHELL, PortBlocks.OYSTER));
        assertEquals(
            new Resolved(PortBlocks.SEA_SHELL, PortBlocks.CLAM),
            installed.underwater(deep, 0, 64, 0, PortBlocks.SEA_SHELL, PortBlocks.CLAM));
    }

    @Test
    public void onlySurfaceSourceCellsAcceptFloatingAlgae() {
        assertTrue(PortBlocks.ALGAE.isFloatingAlgae(PortBlocks.SARGASSUM));
        assertTrue(PortBlocks.ALGAE.isFloatingAlgae(PortBlocks.RED_ALGAE));
        assertFalse(PortBlocks.ALGAE.isFloatingAlgae(PortBlocks.GUTWEED));
        assertFalse(PortBlocks.SEAGRASS.isFloatingAlgae(0));
        assertTrue(BlockAquaticPlant.exposedSource(column(Blocks.water, 0, Blocks.air), 0, 64, 0));
        assertFalse(BlockAquaticPlant.exposedSource(column(Blocks.water, 3, Blocks.air), 0, 64, 0));
        assertFalse(BlockAquaticPlant.exposedSource(column(Blocks.water, 0, PortBlocks.SHELL), 0, 64, 0));
    }
}
