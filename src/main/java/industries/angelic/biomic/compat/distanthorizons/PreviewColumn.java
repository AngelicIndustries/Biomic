package industries.angelic.biomic.compat.distanthorizons;

/** Biomic's X/Z/Y layout to DH's top-down, contiguous, half-open spans. */
final class PreviewColumn {

    private PreviewColumn() {}

    interface Sink {

        void span(int material, int bottom, int top);
    }

    static void write(byte[] chunk, int x, int z, Sink sink) {
        int base = (x * 16 + z) * 512;
        int top = 512;
        while (top > 0) {
            int bottom = top - 1;
            byte material = chunk[base + bottom];
            while (bottom > 0 && chunk[base + bottom - 1] == material) bottom--;
            sink.span(material & 255, bottom, top);
            top = bottom;
        }
    }
}
