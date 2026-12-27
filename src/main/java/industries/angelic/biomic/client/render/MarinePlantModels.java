package industries.angelic.biomic.client.render;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;

import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Axis;
import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Face;
import industries.angelic.biomic.content.block.BlockAquaticPlant;

/** TFC's barnacles and gutweed, baked in model pixels. Resolve atlas icons at draw time for resource reloads. */
final class MarinePlantModels {

    private static final double[][] FULL = LegacyBlockModelRenderer.uvs(0, 0, 16, 16, 0);
    private static final double[][] REVERSED_U = LegacyBlockModelRenderer.uvs(16, 0, 0, 16, 0);
    private static final Quad[][] BARNACLES = new Quad[6][];
    private static final Quad[][] GUTWEED = new Quad[4][];

    static {
        for (int side = 0; side < BARNACLES.length; side++) BARNACLES[side] = bakeBarnacles(side);
        for (int turn = 0; turn < GUTWEED.length; turn++) GUTWEED[turn] = bakeGutweed(turn);
    }

    private MarinePlantModels() {}

    static void barnacles(Tessellator tess, BlockAquaticPlant block, int supportSide, double x, double y, double z) {
        for (Quad quad : BARNACLES[supportSide]) quad.draw(tess, block.getPlantIcon(quad.layer << 2), x, y, z);
    }

    // The pad is a quarter pixel above the source-water surface, or above the floor in legacy deep patches.
    static void floatingAlgae(Tessellator tess, IIcon icon, int x, int y, int z, boolean exposed) {
        double height = .25 + (exposed ? 16 * 8.0 / 9 : 0);
        int yaw = (ShellModels.turn(x, y, z) & 3) * 90;
        LegacyBlockModelRenderer.face(
            tess,
            icon,
            x,
            y,
            z,
            0,
            height,
            0,
            16,
            height,
            16,
            Face.UP,
            16,
            0,
            0,
            16,
            0,
            Axis.NONE,
            0,
            0,
            0,
            0,
            false,
            yaw);
        LegacyBlockModelRenderer.face(
            tess,
            icon,
            x,
            y,
            z,
            0,
            height,
            0,
            16,
            height,
            16,
            Face.DOWN,
            16,
            16,
            0,
            0,
            0,
            Axis.NONE,
            0,
            0,
            0,
            0,
            false,
            yaw);
    }

    static void gutweed(Tessellator tess, IIcon icon, double x, double y, double z, int tint) {
        int turn = ShellModels.turn((int) x, (int) y, (int) z) & 3;
        tess.setColorOpaque_I(tint);
        for (Quad quad : GUTWEED[turn]) quad.draw(tess, icon, x, y, z);
        tess.setColorOpaque_I(0xFFFFFF);
    }

    static Quad[] bakeBarnacles(int supportSide) {
        // TFC's blockstate rotates the floor model onto the support, with no UV lock.
        int pitch = supportSide == 4 ? 0 : supportSide == 5 ? 180 : 270;
        int yaw = switch (supportSide) {
            case 1 -> 180; // south
            case 2 -> 270; // west
            case 3 -> 90; // east
            default -> 0;
        };
        return new Quad[] { plate(0, 0, Face.DOWN, pitch, yaw), plate(1, .1, Face.UP, pitch, yaw),
            plate(2, .3, Face.UP, pitch, yaw), plate(2, .3, Face.DOWN, pitch, yaw), plate(3, .5, Face.UP, pitch, yaw),
            plate(3, .5, Face.DOWN, pitch, yaw) };
    }

    private static Quad plate(int layer, double height, Face face, int pitch, int yaw) {
        double[][] vertices = LegacyBlockModelRenderer
            .vertices(0, height, 0, 16, height, 16, face, Axis.NONE, 0, 0, 0, 0, false, pitch, yaw);
        return new Quad(layer, vertices, FULL);
    }

    static Quad[] bakeGutweed(int turn) {
        return new Quad[] { blade(-22.5, Face.WEST, turn), blade(-22.5, Face.EAST, turn), blade(22.5, Face.WEST, turn),
            blade(22.5, Face.EAST, turn) };
    }

    private static Quad blade(double angle, Face face, int turn) {
        double[][] vertices = LegacyBlockModelRenderer
            .vertices(8, 0, .2, 8, 16, 15.8, face, Axis.Y, angle, 8, 8, 8, true, turn * 90);
        return new Quad(0, vertices, face == Face.EAST ? REVERSED_U : FULL);
    }

    record Quad(int layer, double[][] vertices, double[][] uv) {

        private void draw(Tessellator tess, IIcon icon, double x, double y, double z) {
            for (int i = 0; i < 4; i++) tess.addVertexWithUV(
                x + vertices[i][0] / 16,
                y + vertices[i][1] / 16,
                z + vertices[i][2] / 16,
                icon.getInterpolatedU(uv[i][0]),
                icon.getInterpolatedV(uv[i][1]));
        }
    }
}
