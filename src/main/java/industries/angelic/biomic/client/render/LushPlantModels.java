package industries.angelic.biomic.client.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Axis;
import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Face;

/** Bake the lush plants in 1.20.4 model pixels. Only the icon lookup depends on the current texture atlas. */
final class LushPlantModels {

    enum Part {
        BASE,
        FLOWER,
        PROPAGULE,
        TOP,
        SIDE,
        TIP,
        STEM
    }

    record Quad(Part part, double[][] vertices, double[][] uv) {

        void draw(Tessellator tessellator, IIcon icon, double x, double y, double z) {
            for (int i = 0; i < 4; i++) {
                tessellator.addVertexWithUV(
                    x + vertices[i][0] / 16,
                    y + vertices[i][1] / 16,
                    z + vertices[i][2] / 16,
                    icon.getInterpolatedU(uv[i][0]),
                    icon.getInterpolatedV(uv[i][1]));
            }
        }
    }

    static final Quad[] BLOSSOM = blossom();
    private static final Quad[][] PROPAGULES = new Quad[5][];
    private static final Quad[][] BIG_CROWNS = new Quad[4][], BIG_STEMS = new Quad[4][];
    private static final Quad[][] SMALL_CROWNS = new Quad[4][], SMALL_STEMS = new Quad[4][];

    static {
        for (int age = 0; age < PROPAGULES.length; age++) PROPAGULES[age] = bakePropagule(age);
        for (int facing = 0; facing < 4; facing++) {
            // Biomic's metadata starts at south, the models face north.
            int rotation = ((facing + 2) & 3) * 90;
            BIG_CROWNS[facing] = bigDripleaf(rotation, true);
            BIG_STEMS[facing] = bigDripleaf(rotation, false);
            SMALL_CROWNS[facing] = smallDripleaf(rotation, true);
            SMALL_STEMS[facing] = smallDripleaf(rotation, false);
        }
    }

    private LushPlantModels() {}

    static Quad[] propagule(int age) {
        return PROPAGULES[age];
    }

    static Quad[] dripleaf(boolean big, boolean crown, int metadata) {
        if (big) return (crown ? BIG_CROWNS : BIG_STEMS)[metadata & 3];
        return (crown ? SMALL_CROWNS : SMALL_STEMS)[metadata & 3];
    }

    private static Quad[] blossom() {
        Builder model = new Builder(0);
        model.box(1, 15.9, 1, 15, 15.9, 15)
            .face(Part.BASE, Face.UP, 1, 1, 15, 15, 0)
            .face(Part.BASE, Face.DOWN, 1, 1, 15, 15, 0);
        petal(model, 8, 0, Axis.Z, -22.5, 90);
        petal(model, -8, 0, Axis.Z, 22.5, 270);
        petal(model, 0, 8, Axis.X, 22.5, 180);
        petal(model, 0, -8, Axis.X, -22.5, 0);
        return model.bake();
    }

    private static void petal(Builder model, double x, double z, Axis axis, double angle, int turn) {
        model.box(x, 15.7, z, x + 16, 15.7, z + 16)
            .rotate(axis, angle, 8, 16, 8, false)
            .face(Part.FLOWER, Face.UP, 0, 0, 16, 16, turn)
            .face(Part.FLOWER, Face.DOWN, 0, 16, 16, 0, -turn);
    }

    private static Quad[] bakePropagule(int age) {
        Builder model = new Builder(0);
        model.cross(Part.PROPAGULE, 1, 14, 16, 8, false, 0, 0, 2, 2);
        model.box(7, 13, 7, 9, 14, 9)
            .sides(Part.PROPAGULE, 0, 2, 2, 3)
            .face(Part.PROPAGULE, Face.UP, 0, 0, 2, 2, 0)
            .face(Part.PROPAGULE, Face.DOWN, 0, 3, 2, 5, 0);
        cotyledon(model, 7, 10.07193, Axis.X, 22.5, 180, 0);
        cotyledon(model, 10.07193, 7, Axis.Z, -22.5, 90, 90);
        cotyledon(model, 7, 3.92807, Axis.X, -22.5, 0, 180);
        cotyledon(model, 3.92807, 7, Axis.Z, 22.5, 270, 270);
        if (age >= 1) {
            int base = age == 1 ? 5 : 10;
            model.box(7, 10, 7, 9, 13, 9)
                .sides(Part.PROPAGULE, 0, 7, 2, 10)
                .face(Part.PROPAGULE, Face.UP, 0, 5, 2, 7, 0)
                .face(Part.PROPAGULE, Face.DOWN, 0, base, 2, base + 2, 0);
        }
        if (age >= 2) {
            int bottom = age == 2 ? 7 : age == 3 ? 3 : 0;
            model.cross(Part.PROPAGULE, 1, bottom, 10, 8, false, 3, bottom, 5, 10);
        }
        return model.bake();
    }

    private static void cotyledon(Builder model, double x, double z, Axis axis, double angle, int up, int down) {
        model.box(x, 13.61104, z, x + 2, 13.61104, z + 2)
            .rotate(axis, angle, 8, 16, 8, false)
            .face(Part.PROPAGULE, Face.UP, 8, 3, 10, 5, up)
            .face(Part.PROPAGULE, Face.DOWN, 6, 3, 8, 5, down);
    }

    private static Quad[] bigDripleaf(int rotation, boolean crown) {
        Builder model = new Builder(rotation);
        if (crown) {
            model.box(0, 15, 0, 16, 15, 16)
                .face(Part.TOP, Face.UP, 0, 0, 16, 16, 0)
                .face(Part.TOP, Face.DOWN, 0, 16, 16, 0, 0);
            model.box(0, 11, 0, 16, 15, 0.002)
                .face(Part.TIP, Face.NORTH, 0, 0, 16, 4, 0)
                .face(Part.TIP, Face.SOUTH, 16, 0, 0, 4, 0);
            for (double x : new double[] { 0, 15.998 }) {
                model.box(x, 11, 0, x + 0.002, 15, 16)
                    .face(Part.SIDE, Face.EAST, 16, 0, 0, 4, 0)
                    .face(Part.SIDE, Face.WEST, 0, 0, 16, 4, 0);
            }
        }
        model.cross(Part.STEM, 3, 0, crown ? 15 : 16, 12, true, 3, 0, 14, 16);
        return model.bake();
    }

    private static Quad[] smallDripleaf(int rotation, boolean crown) {
        Builder model = new Builder(rotation);
        if (crown) {
            model.box(8, 2.99, 8, 15, 2.99, 15)
                .face(Part.TOP, Face.UP, 8, 8, 0, 0, 0)
                .face(Part.TOP, Face.DOWN, 8, 0, 0, 8, 0);
            model.box(1, 8, 1, 8, 8, 8)
                .face(Part.TOP, Face.UP, 0, 0, 8, 8, 0)
                .face(Part.TOP, Face.DOWN, 0, 8, 8, 0, 0);
            model.box(1, 12, 8, 8, 12, 15)
                .face(Part.TOP, Face.UP, 0, 0, 8, 8, 270)
                .face(Part.TOP, Face.DOWN, 8, 0, 0, 8, 270);
            model.box(8, 2, 8, 15, 3, 15)
                .sides(Part.SIDE, 0, 0, 8, 1);
            model.box(1, 7, 1.01, 8, 8, 8)
                .sides(Part.SIDE, 0, 0, 8, 1);
            model.box(1, 11, 8, 8, 12, 15)
                .sides(Part.SIDE, 0, 0, 8, 1);
            model.cross(Part.STEM, 3.5, 0, 14, 8, false, 4, 0, 12, 14);
        } else {
            model.cross(Part.STEM, 3.5, 0, 16, 8, false, 3, 0, 14, 16);
        }
        return model.bake();
    }

    private static final class Builder {

        private final List<Quad> faces = new ArrayList<>();
        private final int rotation;

        Builder(int rotation) {
            this.rotation = rotation;
        }

        Element box(double x0, double y0, double z0, double x1, double y1, double z1) {
            return new Element(this, x0, y0, z0, x1, y1, z1, Axis.NONE, 0, 0, 0, 0, false);
        }

        void cross(Part part, double radius, double bottom, double top, double z, boolean rescale, double u0, double v0,
            double u1, double v1) {
            for (int angle : new int[] { 45, -45 }) {
                box(8 - radius, bottom, z, 8 + radius, top, z).rotate(Axis.Y, angle, 8, 8, z, rescale)
                    .face(part, Face.NORTH, u0, v0, u1, v1, 0)
                    .face(part, Face.SOUTH, u0, v0, u1, v1, 0);
            }
        }

        Quad[] bake() {
            return faces.toArray(new Quad[0]);
        }
    }

    private record Element(Builder model, double x0, double y0, double z0, double x1, double y1, double z1, Axis axis,
        double angle, double ox, double oy, double oz, boolean rescale) {

        Element rotate(Axis axis, double angle, double ox, double oy, double oz, boolean rescale) {
            return new Element(model, x0, y0, z0, x1, y1, z1, axis, angle, ox, oy, oz, rescale);
        }

        Element sides(Part part, double u0, double v0, double u1, double v1) {
            for (Face face : new Face[] { Face.NORTH, Face.SOUTH, Face.WEST, Face.EAST }) {
                face(part, face, u0, v0, u1, v1, 0);
            }
            return this;
        }

        Element face(Part part, Face face, double u0, double v0, double u1, double v1, int turn) {
            double[][] vertices = LegacyBlockModelRenderer
                .vertices(x0, y0, z0, x1, y1, z1, face, axis, angle, ox, oy, oz, rescale, model.rotation);
            model.faces.add(new Quad(part, vertices, LegacyBlockModelRenderer.uvs(u0, v0, u1, v1, turn)));
            return this;
        }
    }
}
