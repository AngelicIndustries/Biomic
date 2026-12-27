package industries.angelic.biomic.client.render;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Arrays;

import org.junit.Test;

import industries.angelic.biomic.client.render.LushPlantModels.Part;
import industries.angelic.biomic.client.render.LushPlantModels.Quad;

public class LushPlantModelsTest {

    @Test
    public void blossomPetalsPointOutwardOnBothFaces() {
        int petals = 0;
        for (Quad quad : LushPlantModels.BLOSSOM) {
            if (quad.part() != Part.FLOWER) continue;
            petals++;
            for (int i = 0; i < 4; i++) {
                // The tips of the sloping petals are below the central flower.
                assertEquals(quad.vertices()[i][1] < 12 ? 0 : 16, quad.uv()[i][1], 0);
            }
        }
        assertEquals(8, petals);
    }

    @Test
    public void propaguleLeavesHaveDistinctUpperAndLowerCropsAndRootsGrowDownward() {
        int[] bottoms = { 13, 10, 7, 3, 0 };
        for (int age = 0; age < bottoms.length; age++) {
            Quad[] model = LushPlantModels.propagule(age);
            assertEquals(
                bottoms[age],
                Arrays.stream(model)
                    .filter(q -> q.uv()[0][0] < 6)
                    .flatMap(q -> Arrays.stream(q.vertices()))
                    .mapToDouble(v -> v[1])
                    .min()
                    .getAsDouble(),
                1e-8);
            int leaves = 0;
            for (Quad q : model) {
                if (q.uv()[0][0] < 6) continue;
                leaves++;
                int start = LegacyBlockModelRenderer.facing(q.vertices()) == LegacyBlockModelRenderer.Face.UP ? 8 : 6;
                assertEquals(
                    start,
                    Arrays.stream(q.uv())
                        .mapToDouble(v -> v[0])
                        .min()
                        .getAsDouble(),
                    0);
                assertEquals(
                    start + 2,
                    Arrays.stream(q.uv())
                        .mapToDouble(v -> v[0])
                        .max()
                        .getAsDouble(),
                    0);
                assertEquals(
                    3,
                    Arrays.stream(q.uv())
                        .mapToDouble(v -> v[1])
                        .min()
                        .getAsDouble(),
                    0);
                assertEquals(
                    5,
                    Arrays.stream(q.uv())
                        .mapToDouble(v -> v[1])
                        .max()
                        .getAsDouble(),
                    0);
            }
            assertEquals(8, leaves);
            if (age >= 1) {
                Quad cap = Arrays.stream(model)
                    .filter(
                        q -> q.vertices()[0][1] == 10
                            && LegacyBlockModelRenderer.facing(q.vertices()) == LegacyBlockModelRenderer.Face.DOWN)
                    .findFirst()
                    .get();
                assertArrayEquals(new double[] { 0, age == 1 ? 5 : 10 }, cap.uv()[0], 0);
            }
            if (age >= 2) {
                Quad root = model[model.length - 1];
                assertArrayEquals(new double[] { 3, bottoms[age] }, root.uv()[0], 0);
                assertArrayEquals(new double[] { 3, 10 }, root.uv()[1], 0);
            }
        }
    }

    @Test
    public void dripleafFacingsKeepDifferentLeafTurnsAndStemWidths() {
        double[][] tips = { { 0, 15, 16 }, { 0, 15, 0 }, { 16, 15, 0 }, { 16, 15, 16 } };
        double[][] firstCorners = { { 8, 8 }, { 0, 0 }, { 8, 0 } };
        for (int facing = 0; facing < 4; facing++) {
            Quad[] small = LushPlantModels.dripleaf(false, true, facing | 4);
            for (int i = 0; i < 3; i++) {
                assertArrayEquals(firstCorners[i], small[i * 2].uv()[0], 0);
            }
            Quad upper = small[small.length - 1];
            assertArrayEquals(new double[] { 4, 0 }, upper.uv()[0], 0);
            assertArrayEquals(new double[] { 12, 14 }, upper.uv()[2], 0);
            Quad lower = LushPlantModels.dripleaf(false, false, facing)[0];
            assertArrayEquals(new double[] { 3, 0 }, lower.uv()[0], 0);
            assertArrayEquals(new double[] { 14, 16 }, lower.uv()[2], 0);
            assertEquals(7, width(lower), 1e-8);
            for (boolean crown : new boolean[] { true, false }) {
                Quad[] big = LushPlantModels.dripleaf(true, crown, facing);
                if (crown) assertArrayEquals(tips[facing], big[2].vertices()[0], 1e-8);
                assertEquals(6 * Math.sqrt(2), width(big[big.length - 1]), 1e-8);
            }
        }
    }

    private static double width(Quad face) {
        double[] a = face.vertices()[0], b = face.vertices()[3];
        return Math.hypot(a[0] - b[0], a[2] - b[2]);
    }
}
