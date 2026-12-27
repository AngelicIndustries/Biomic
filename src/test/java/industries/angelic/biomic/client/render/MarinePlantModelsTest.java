package industries.angelic.biomic.client.render;

import org.junit.Assert;
import org.junit.Test;

import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Face;
import industries.angelic.biomic.client.render.MarinePlantModels.Quad;

public class MarinePlantModelsTest {

    private static final double EPSILON = 1e-8;

    @Test
    public void barnacleLayersFaceAwayFromEachSupportWithTheBackingFlush() {
        Face[] supports = { Face.NORTH, Face.SOUTH, Face.WEST, Face.EAST, Face.DOWN, Face.UP };
        int[] axes = { 2, 2, 0, 0, 1, 1 };
        double[] depths = { 0, .1, .3, .3, .5, .5 };
        int[] layers = { 0, 1, 2, 2, 3, 3 };
        for (int side = 0; side < supports.length; side++) {
            Quad[] quads = MarinePlantModels.bakeBarnacles(side);
            Assert.assertEquals(layers.length, quads.length);
            for (int i = 0; i < quads.length; i++) {
                Quad quad = quads[i];
                Assert.assertEquals(layers[i], quad.layer());
                boolean backing = i == 0 || i == 3 || i == 5;
                Assert.assertEquals(
                    supports[backing ? side : side ^ 1],
                    LegacyBlockModelRenderer.facing(quad.vertices()));
                double expected = side % 2 == 0 ? depths[i] : 16 - depths[i];
                for (double[] vertex : quad.vertices()) Assert.assertEquals(expected, vertex[axes[side]], EPSILON);
            }
            // On walls the top row of the outward sprite must stay on top after rotation.
            if (side < 4) Assert.assertEquals(16, quads[1].vertices()[0][1], EPSILON);
        }
    }

    @Test
    public void gutweedUsesTwoRescaledUprightPlanesWithContinuousUvsAcrossBothFaces() {
        double offset = 7.8 * Math.tan(Math.toRadians(22.5));
        for (int turn = 0; turn < 4; turn++) {
            Quad[] quads = MarinePlantModels.bakeGutweed(turn);
            Assert.assertEquals(4, quads.length);
            for (int plane = 0; plane < 2; plane++) {
                Quad front = quads[plane * 2], back = quads[plane * 2 + 1];
                double dx = plane == 0 ? offset : -offset;
                double[] x = { 8 + dx, 15.8, 8 - dx, .2 };
                double[] z = { .2, 8 + dx, 15.8, 8 - dx };
                Assert.assertArrayEquals(new double[] { x[turn], 16, z[turn] }, front.vertices()[0], EPSILON);
                for (int i = 0; i < 4; i++) {
                    Assert.assertEquals(16 - front.vertices()[i][1], front.uv()[i][1], EPSILON);
                    Assert.assertArrayEquals(front.vertices()[i], back.vertices()[3 - i], EPSILON);
                    Assert.assertArrayEquals(front.uv()[i], back.uv()[3 - i], EPSILON);
                }
            }
        }
    }
}
