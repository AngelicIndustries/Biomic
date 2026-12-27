package industries.angelic.biomic.client.render;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import industries.angelic.biomic.content.gardens.BlockSoulSpore;
import industries.angelic.biomic.content.gardens.GardensContent;

public class GardensSoulSporeRendererTest {

    @Test
    public void ceilingModelReversesVerticalTextureCoordinatesOnly() {
        assertArrayEquals(new double[] { .125, .875 }, GardensSoulSporeRenderer.verticalUvs(.125, .875, false), 0);
        assertArrayEquals(new double[] { .875, .125 }, GardensSoulSporeRenderer.verticalUvs(.125, .875, true), 0);
    }

    @Test
    public void flipsOnlyTheDownwardStatesSelectedByPinnedBlockstates() {
        assertFalse(GardensContent.SOUL_SPORE.flipModel(BlockSoulSpore.DOWN));
        assertTrue(GardensContent.SOUL_SPORE.flipModel(BlockSoulSpore.DOWN | BlockSoulSpore.TOP));
        assertFalse(GardensContent.SOUL_SPORE.flipModel(BlockSoulSpore.TOP));
        assertTrue(GardensContent.GLOWING_SOUL_SPORE.flipModel(BlockSoulSpore.DOWN));
        assertFalse(GardensContent.GLOWING_SOUL_SPORE.flipModel(0));
    }

    @Test
    public void mirroredModelsVaryByPositionAndAgreeAcrossBlistercrownHalves() {
        assertEquals(GardensContent.SOUL_SPORE.getRenderType(), GardensContent.TALL_BLISTERCROWN.getRenderType());
        boolean normal = false, mirrored = false;
        for (int x = -16; x < 16; x++) {
            boolean lower = GardensSoulSporeRenderer.mirrored(GardensContent.TALL_BLISTERCROWN, 0, x, 62, 13);
            assertEquals(lower, GardensSoulSporeRenderer.mirrored(GardensContent.TALL_BLISTERCROWN, 8, x, 63, 13));
            assertEquals(
                lower,
                GardensSoulSporeRenderer.mirrored(GardensContent.SOUL_SPORE, BlockSoulSpore.TOP, x, 62, 13));
            assertEquals(
                lower,
                GardensSoulSporeRenderer.mirrored(GardensContent.GLOWING_SOUL_SPORE, BlockSoulSpore.DOWN, x, 62, 13));
            normal |= !lower;
            mirrored |= lower;
        }
        assertTrue(normal && mirrored);
    }
}
