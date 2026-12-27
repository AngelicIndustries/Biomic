package industries.angelic.biomic.client.render;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

import com.google.gson.JsonParser;

public class ShellModelsTest {

    private static ShellModels.Model baked(String kind) throws Exception {
        String path = "/assets/biomic/models/ports/tfc_" + kind + ".json";
        try (InputStream stream = ShellModelsTest.class.getResourceAsStream(path)) {
            assertNotNull(path, stream);
            return ShellModels.bake(
                new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject());
        }
    }

    @Test
    public void allSixDriftwoodShapesCanFaceAllFourDirections() throws Exception {
        for (int variant = 0; variant < 6; variant++) {
            for (int yaw = 0; yaw < 4; yaw++) assertEquals(variant, ShellModels.driftwoodVariant(4 * variant + yaw));
            float min = Float.POSITIVE_INFINITY;
            boolean sloping = false;
            for (var face : baked("driftwood_" + variant).faces()) {
                for (int i = 0; i < 4; i++) {
                    float[] v = face.vertices()[i], w = face.vertices()[(i + 1) & 3];
                    min = Math.min(min, v[1]);
                    int axes = (v[0] == w[0] ? 0 : 1) + (v[1] == w[1] ? 0 : 1) + (v[2] == w[2] ? 0 : 1);
                    sloping |= axes > 1;
                }
            }
            assertEquals(.005, min, 1e-6);
            assertTrue("Expected rotated parts in driftwood " + variant, sloping);
        }
    }

    @Test
    public void rotationUsesTheSpecifiedPivotBeforeGrounding() throws Exception {
        // First north face in variant 1, rotated -22.5 degrees around X through (7,0,0).
        float[][] vertices = baked("driftwood_1").faces()
            .get(0)
            .vertices();
        double angle = Math.toRadians(22.5);
        assertEquals(9.0 / 16, vertices[0][0], 1e-6);
        assertEquals((Math.cos(angle) - 2 * Math.sin(angle)) / 16, vertices[0][2], 1e-6);
        assertEquals(2 * Math.cos(angle) / 16, vertices[0][1] - vertices[1][1], 1e-6);
    }

    @Test
    public void urchinSpinesKeepOnlyTheirTwoExplicitSidesAndRotatedUvs() throws Exception {
        var faces = baked("sea_urchin").faces();
        assertEquals(6 + 4 * 2, faces.size());
        for (int i = 6; i < faces.size(); i += 2) {
            var front = faces.get(i);
            var back = faces.get(i + 1);
            assertArrayEquals(new double[] { 1, 9 }, front.uv()[0], 0);
            for (int j = 0; j < 4; j++) assertArrayEquals(front.vertices()[j], back.vertices()[3 - j], 0);
        }
    }
}
