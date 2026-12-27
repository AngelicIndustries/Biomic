package industries.angelic.biomic.content;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

import javax.imageio.ImageIO;

import org.junit.Assert;
import org.junit.Test;

public class RuPlantVariantsTest {

    @Test
    public void bothTrapHalvesPreserveOpenAndClosedStates() {
        String id = "regions_unexplored:dusktrap";
        for (String half : new String[] { "lower", "upper" }) {
            for (String closed : new String[] { "false", "true" }) {
                int metadata = RuDecorationPaletteMetadata.doublePlantMetadata(id, half, closed);
                Assert.assertEquals(
                    id + "[closed=" + closed + ",half=" + half + "]",
                    RuDecorationPaletteMetadata.doublePlantState(id, metadata));
            }
        }
        Assert.assertEquals(8, RuDecorationPaletteMetadata.doublePlantMetadata(id, "upper", null));
        for (int age = 0; age < 3; age++) Assert.assertEquals(age, RuDecorationPaletteMetadata.duskmelonAge(age));
        Assert.assertEquals(0, RuDecorationPaletteMetadata.duskmelonAge(15));
    }

    @Test
    public void barleyAndRootsFollowThePositionSeed() {
        for (int count : new int[] { 2, 3 }) {
            int seen = 0;
            for (int x = -1010; x < -900; x++) {
                int z = 15 * x;
                long hash = (long) (x * 3129871) ^ z * 116129781L ^ 72L;
                long seed = (hash * hash * 42317861L + hash * 11L) >> 16;
                int expected = Math.abs((int) new Random(seed).nextLong()) % count;
                int variant = RuDecorationPaletteMetadata.modelVariant(x, 72, z, count);
                Assert.assertEquals(expected, variant);
                seen |= 1 << variant;
            }
            Assert.assertEquals((1 << count) - 1, seen);
        }
    }

    @Test
    public void everyNewVariantFitsTheAtlas() throws IOException {
        String base = "/assets/biomic/textures/blocks/ru_variants/";
        for (String name : new String[] { "duskmelon_stage1", "duskmelon_stage2", "dusktrap_bottom_closed",
            "dusktrap_top_closed", "dusk_leaf", "barley_top_2", "barley_top_3", "cobalt_roots_2",
            "ashen_grass_smouldering" }) {
            try (InputStream stream = getClass().getResourceAsStream(base + name + ".png")) {
                Assert.assertNotNull(name, stream);
                BufferedImage image = ImageIO.read(stream);
                Assert.assertEquals(name, 16, image.getWidth());
                Assert.assertEquals(name, name.equals("ashen_grass_smouldering") ? 64 : 16, image.getHeight());
            }
        }
        Assert.assertNotNull(getClass().getResource(base + "ashen_grass_smouldering.png.mcmeta"));
    }
}
