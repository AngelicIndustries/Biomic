package industries.angelic.biomic.client.render;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Face;
import industries.angelic.biomic.client.render.SculkRenderer.Quad;
import industries.angelic.biomic.client.render.SculkRenderer.Texture;

public class SculkRendererTest {

    private static final double EPSILON = 1e-8;

    @Test
    public void sensorTendrilsKeepEachTexelAtTheSamePositionFromBothSides() {
        assertEquals(14, SculkRenderer.SENSOR.size());
        int count = 0;
        for (Quad quad : SculkRenderer.SENSOR) {
            if (quad.texture() != Texture.DETAIL) continue;
            count++;
            for (int i = 0; i < 4; i++) {
                double[] vertex = quad.vertices()[i];
                // The outer edge has U=12 on the left and right pairs of tendrils alike.
                assertEquals(Math.abs(vertex[0] - 8) > 5 ? 12 : 4, quad.uv()[i][0], EPSILON);
                assertEquals(24 - vertex[1], quad.uv()[i][1], EPSILON);
            }
        }
        assertEquals(8, count);
    }

    @Test
    public void shriekerHasFiveInsetFacesWithUprightInnerWalls() {
        assertEquals(16, SculkRenderer.SHRIEKER.size());
        int innerFaces = 0;
        for (Quad quad : SculkRenderer.SHRIEKER) {
            Face face = LegacyBlockModelRenderer.facing(quad.vertices());
            if (quad.texture() == Texture.TOP && face == Face.DOWN) {
                for (double[] vertex : quad.vertices()) assertEquals(14.98, vertex[1], EPSILON);
                innerFaces++;
            }
            if (quad.texture() != Texture.SIDE || quad.vertices()[0][1] <= 8) continue;
            int axis = face == Face.WEST || face == Face.EAST ? 0 : 2;
            boolean positive = face == Face.SOUTH || face == Face.EAST;
            if (quad.vertices()[0][axis] == (positive ? 15 : 1)) continue;
            innerFaces++;
            for (int i = 0; i < 4; i++) {
                assertEquals(positive ? 1.02 : 14.98, quad.vertices()[i][axis], EPSILON);
                assertEquals(16 - quad.vertices()[i][1], quad.uv()[i][1], EPSILON);
            }
        }
        assertEquals(5, innerFaces);
    }

    @Test
    public void eachVeinPlaneHasTwoWorldAlignedFaces() {
        int[] counts = new int[6];
        for (Quad quad : SculkRenderer.VEINS) {
            int side = Integer.numberOfTrailingZeros(quad.mask());
            assertEquals(1 << side, quad.mask());
            counts[side]++;
            Face face = LegacyBlockModelRenderer.facing(quad.vertices());
            int axis = side < 2 ? 1 : side < 4 ? 2 : 0;
            for (int i = 0; i < 4; i++) {
                double[] vertex = quad.vertices()[i];
                assertEquals(side % 2 == 0 ? .1 : 15.9, vertex[axis], EPSILON);
                double u = switch (face) {
                    case NORTH -> 16 - vertex[0];
                    case EAST -> 16 - vertex[2];
                    case WEST -> vertex[2];
                    default -> vertex[0];
                };
                double v = face == Face.UP ? vertex[2] : face == Face.DOWN ? 16 - vertex[2] : 16 - vertex[1];
                assertArrayEquals(new double[] { u, v }, quad.uv()[i], EPSILON);
            }
        }
        assertArrayEquals(new int[] { 2, 2, 2, 2, 2, 2 }, counts);
    }
}
