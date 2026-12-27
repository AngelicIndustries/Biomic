package industries.angelic.biomic.compat.distanthorizons;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.junit.Test;

public class PreviewColumnTest {

    @Test
    public void islandAndWaterHaveSeparateSpans() {
        byte[] chunk = new byte[256 * 512];
        int base = (3 * 16 + 14) * 512;
        Arrays.fill(chunk, base, base + 169, (byte) 2);
        Arrays.fill(chunk, base + 169, base + 191, (byte) 5);
        Arrays.fill(chunk, base + 350, base + 380, (byte) 4);
        List<String> spans = new ArrayList<>();
        PreviewColumn.write(chunk, 3, 14, (id, bottom, top) -> spans.add(id + "/" + bottom + "/" + top));
        assertEquals(Arrays.asList("0/380/512", "4/350/380", "0/191/350", "5/169/191", "2/0/169"), spans);
    }

    @Test
    public void roundTripsAllColumnsIncludingHeightLimits() {
        byte[] chunk = new byte[256 * 512];
        new Random(42).nextBytes(chunk);
        Arrays.fill(chunk, 0, 512, (byte) 0);
        Arrays.fill(chunk, chunk.length - 512, chunk.length, (byte) 255);
        byte[] restored = new byte[chunk.length];
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            int base = (x * 16 + z) * 512;
            int[] next = { 512 };
            PreviewColumn.write(chunk, x, z, (id, bottom, top) -> {
                assertTrue(id >= 0 && id <= 255);
                assertEquals(next[0], top);
                assertTrue(top > bottom);
                Arrays.fill(restored, base + bottom, base + top, (byte) id);
                next[0] = bottom;
            });
            assertEquals(0, next[0]);
        }
        assertArrayEquals(chunk, restored);
    }
}
