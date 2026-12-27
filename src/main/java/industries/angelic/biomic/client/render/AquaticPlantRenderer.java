package industries.angelic.biomic.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Face;
import industries.angelic.biomic.content.block.BlockAquaticPlant;
import industries.angelic.biomic.content.ports.PortBlocks;

/** Recreates the exact vanilla cross, seagrass, and floor-coral-fan model families on Forge 1.7. */
public final class AquaticPlantRenderer implements ISimpleBlockRenderingHandler {

    private static final double PIXEL = 1.0D / 16.0D;
    private static final boolean ANGELICA_PRESENT = cpw.mods.fml.common.Loader.isModLoaded("angelica");

    private final int renderId;
    private final boolean inventory3d;

    public AquaticPlantRenderer(int renderId) {
        this(renderId, true);
    }

    public AquaticPlantRenderer(int renderId, boolean inventory3d) {
        this.renderId = renderId;
        this.inventory3d = inventory3d;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        Tessellator tessellator = Tessellator.instance;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        render(tessellator, (BlockAquaticPlant) block, metadata, null, 0, 0, 0);
        tessellator.draw();
        GL11.glPopMatrix();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        // These blocks contain source water. Vanilla culls neighboring water against Material.water,
        // so we must also draw the fluid in the plant cell (especially its exposed top surface).
        if (net.minecraftforge.client.ForgeHooksClient.getWorldRenderPass() == 1) {
            return renderWater(world, x, y, z, renderer);
        }
        // Foliage is cutout geometry, not translucent fluid. Mixing both in pass 1
        // leaves dark transparent texels above the waterline in modern chunk renderers.
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        render(tessellator, (BlockAquaticPlant) block, world.getBlockMetadata(x, y, z), world, x, y, z);
        return true;
    }

    public static boolean renderWater(IBlockAccess world, int x, int y, int z, RenderBlocks renderer) {
        IBlockAccess previous = renderer.blockAccess;
        try {
            renderer.blockAccess = new AquaticWaterAccess(world);
            // The mesher still sees the enclosing plant's registry ID. Merely asking
            // RenderBlocks for a water texture does not select the shader's water material.
            if (ANGELICA_PRESENT) AngelicaAquaticMaterial.beginWater();
            return renderer.renderBlockLiquid(net.minecraft.init.Blocks.water, x, y, z);
        } finally {
            renderer.blockAccess = previous;
            if (ANGELICA_PRESENT) AngelicaAquaticMaterial.endWater();
        }
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return inventory3d;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }

    private static void render(Tessellator tess, BlockAquaticPlant block, int metadata, IBlockAccess world, int x,
        int y, int z) {
        IIcon icon = block.getPlantIcon(metadata);
        if (block == PortBlocks.ALGAE) {
            if (metadata == PortBlocks.SEA_PALM) renderSeaPalm(tess, icon, block.getIcon(1, metadata), x, y, z);
            else if (metadata == PortBlocks.GUTWEED) {
                int tint = world == null ? net.minecraft.world.ColorizerGrass.getGrassColor(.5, 1)
                    : industries.angelic.biomic.client.HostedBiomeColors.biome(world, x, y, z)
                        .getBiomeGrassColor(x, y, z);
                MarinePlantModels.gutweed(tess, icon, x, y, z, tint);
            } else if (block.isFloatingAlgae(metadata)) {
                boolean exposed = world == null || world.isAirBlock(x, y + 1, z);
                MarinePlantModels.floatingAlgae(tess, icon, x, y, z, exposed);
            }
            return;
        }
        if (block == PortBlocks.SEAGRASS) {
            renderSeagrass(tess, icon, x, y, z);
            return;
        }
        switch (block.getKind()) {
            case KELP, CORAL_PLANT, PLANT -> renderCross(tess, icon, x, y, z);
            case WALL -> {
                int faces = world == null ? 1 << 4 : BlockAquaticPlant.barnacleFaces(world, x, y, z);
                for (int side = 0; side < 6; side++)
                    if ((faces & (1 << side)) != 0) MarinePlantModels.barnacles(tess, block, side, x, y, z);
            }
            case FLAT -> ShellModels.render(
                tess,
                PortBlocks.SHELLS[Math.min(metadata & 15, PortBlocks.SHELLS.length - 1)],
                x,
                y,
                z,
                ShellModels.turn(x, y, z));
            case SEAGRASS -> renderSeagrass(tess, icon, x, y, z);
            case SEA_PICKLE -> renderSeaPickles(tess, icon, metadata, x, y, z);
            case CORAL_FAN -> renderCoralFan(tess, icon, x, y, z);
        }
    }

    private static final Face[] PALM_SIDES = { Face.NORTH, Face.EAST, Face.SOUTH, Face.WEST };

    // TFC packs the hanging fronds into the side sprite and the narrow stem beside the crown in the top sprite.
    private static void renderSeaPalm(Tessellator tess, IIcon fronds, IIcon top, double x, double y, double z) {
        for (Face side : PALM_SIDES) {
            boolean north = side == Face.NORTH;
            LegacyBlockModelRenderer
                .face(tess, fronds, x, y, z, 2, 2, 2, 14, 13, 14, side, north ? 0 : 2, 0, north ? 13 : 14, 11, 0);
            LegacyBlockModelRenderer.face(tess, top, x, y, z, 7, 0, 7, 9, 8, 9, side, 0, 0, 2, 8, 0);
        }
        LegacyBlockModelRenderer.face(tess, top, x, y, z, 2, 2, 2, 14, 13, 14, Face.UP, 2, 2, 14, 14, 0);
        LegacyBlockModelRenderer.face(tess, top, x, y, z, 7, 0, 7, 9, 8, 9, Face.UP, 0, 0, 2, 2, 0);
        LegacyBlockModelRenderer.face(tess, top, x, y, z, 7, 0, 7, 9, 8, 9, Face.DOWN, 0, 0, 2, 2, 0);
    }

    /**
     * Vanilla's one to four sea pickles: each a 4-wide body with its UV regions of the sea_pickle texture, a cap,
     * and two crossed tentacle planes on top. Bodies: x, z of the corner and height, in pixels.
     */
    private static final int[][][] PICKLES = { { { 6, 6, 6 } }, { { 3, 3, 6 }, { 8, 8, 4 } },
        { { 6, 9, 6 }, { 2, 2, 4 }, { 8, 4, 6 } }, { { 2, 2, 6 }, { 9, 10, 4 }, { 9, 2, 6 }, { 2, 8, 7 } } };

    private static void renderSeaPickles(Tessellator tess, IIcon icon, int metadata, double x, double y, double z) {
        // Vanilla chooses one of four equally weighted Y rotations for the entire cluster.
        long seed = (long) ((int) x * 3129871) ^ ((long) z * 116129781L) ^ (int) y;
        seed = (seed * seed * 42317861L + seed * 11L) >> 16;
        var random = new industries.angelic.biomic.world.modern.noise.ModernLegacyRandom(seed);
        int rotation = (Math.abs((int) random.nextLong()) & 3) * 90;
        for (int[] pickle : PICKLES[Math.min(3, metadata & 15)]) {
            double x0 = pickle[0], z0 = pickle[1], h = pickle[2], x1 = x0 + 4, z1 = z0 + 4;
            pickleFace(tess, icon, x, y, z, x0, 0, z0, x1, h, z1, Face.NORTH, 4, 5, 8, 5 + h, rotation);
            pickleFace(tess, icon, x, y, z, x0, 0, z0, x1, h, z1, Face.SOUTH, 0, 5, 4, 5 + h, rotation);
            pickleFace(tess, icon, x, y, z, x0, 0, z0, x1, h, z1, Face.WEST, 8, 5, 12, 5 + h, rotation);
            pickleFace(tess, icon, x, y, z, x0, 0, z0, x1, h, z1, Face.EAST, 12, 5, 16, 5 + h, rotation);
            pickleFace(tess, icon, x, y, z, x0, 0, z0, x1, h, z1, Face.UP, 4, 1, 8, 5, rotation);
            pickleFace(tess, icon, x, y, z, x0, 0, z0, x1, h, z1, Face.DOWN, 8, 1, 12, 5, rotation);
            // The cap's transparent center reveals a second upward face just below the rim.
            pickleFace(tess, icon, x, y, z, x0, h - .05, z0, x1, h - .05, z1, Face.UP, 8, 1, 12, 5, rotation);

            double cx = x0 + 2, cz = z0 + 2, top = h + 2.7, bottom = h - .8;
            pickleTentacle(tess, icon, x, y, z, cx, cz, bottom, top, Face.NORTH, 1, 3, rotation);
            pickleTentacle(tess, icon, x, y, z, cx, cz, bottom, top, Face.SOUTH, 3, 1, rotation);
            pickleTentacle(tess, icon, x, y, z, cx, cz, bottom, top, Face.WEST, 13, 15, rotation);
            pickleTentacle(tess, icon, x, y, z, cx, cz, bottom, top, Face.EAST, 15, 13, rotation);
        }
    }

    private static void pickleFace(Tessellator tess, IIcon icon, double x, double y, double z, double x0, double y0,
        double z0, double x1, double y1, double z1, Face face, double u0, double v0, double u1, double v1,
        int rotation) {
        LegacyBlockModelRenderer.face(
            tess,
            icon,
            x,
            y,
            z,
            x0,
            y0,
            z0,
            x1,
            y1,
            z1,
            face,
            u0,
            v0,
            u1,
            v1,
            0,
            LegacyBlockModelRenderer.Axis.NONE,
            0,
            0,
            0,
            0,
            false,
            rotation);
    }

    private static void pickleTentacle(Tessellator tess, IIcon icon, double x, double y, double z, double cx, double cz,
        double bottom, double top, Face face, int u0, int u1, int rotation) {
        double dx = face == Face.NORTH || face == Face.SOUTH ? .5 : 0, dz = .5 - dx;
        LegacyBlockModelRenderer.face(
            tess,
            icon,
            x,
            y,
            z,
            cx - dx,
            bottom,
            cz - dz,
            cx + dx,
            top,
            cz + dz,
            face,
            u0,
            0,
            u1,
            5,
            0,
            LegacyBlockModelRenderer.Axis.Y,
            45,
            cx,
            8,
            cz,
            true,
            rotation);
    }

    static void renderCross(Tessellator tessellator, IIcon icon, double originX, double originY, double originZ) {
        // The 0.8..15.2 inset and diagonal endpoints are vanilla block/cross after its rescaled 45-degree rotation.
        verticalQuad(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(0.8D, 0, 0.8D),
            point(15.2D, 0, 15.2D),
            point(15.2D, 16, 15.2D),
            point(0.8D, 16, 0.8D));
        verticalQuad(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(0.8D, 0, 15.2D),
            point(15.2D, 0, 0.8D),
            point(15.2D, 16, 0.8D),
            point(0.8D, 16, 15.2D));
    }

    private static void renderSeagrass(Tessellator tessellator, IIcon icon, double originX, double originY,
        double originZ) {
        verticalQuad(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(0, 0, 4),
            point(16, 0, 4),
            point(16, 16, 4),
            point(0, 16, 4));
        verticalQuad(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(12, 0, 0),
            point(12, 0, 16),
            point(12, 16, 16),
            point(12, 16, 0));
        verticalQuad(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(4, 0, 16),
            point(4, 0, 0),
            point(4, 16, 0),
            point(4, 16, 16));
        verticalQuad(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(16, 0, 12),
            point(0, 0, 12),
            point(0, 16, 12),
            point(16, 16, 12));
    }

    private static void renderCoralFan(Tessellator tessellator, IIcon icon, double originX, double originY,
        double originZ) {
        horizontalRotated(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(8, 0, 0),
            point(24, 0, 0),
            point(24, 0, 16),
            point(8, 0, 16),
            point(8, 0, 0),
            Axis.Z,
            22.5D,
            90);
        horizontalRotated(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(-8, 0, 0),
            point(8, 0, 0),
            point(8, 0, 16),
            point(-8, 0, 16),
            point(8, 0, 0),
            Axis.Z,
            -22.5D,
            270);
        horizontalRotated(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(0, 0, 8),
            point(16, 0, 8),
            point(16, 0, 24),
            point(0, 0, 24),
            point(0, 0, 8),
            Axis.X,
            -22.5D,
            180);
        horizontalRotated(
            tessellator,
            icon,
            originX,
            originY,
            originZ,
            point(0, 0, -8),
            point(16, 0, -8),
            point(16, 0, 8),
            point(0, 0, 8),
            point(0, 0, 8),
            Axis.X,
            22.5D,
            0);
    }

    private static final double[][] VERTICAL_UV = { { 0, 16 }, { 16, 16 }, { 16, 0 }, { 0, 0 } };

    private static void verticalQuad(Tessellator tessellator, IIcon icon, double originX, double originY,
        double originZ, Point a, Point b, Point c, Point d) {
        // Each visible face has its own left edge. Reverse U with the winding and keep the tips at V=0.
        Point[] points = { a, b, c, d };
        for (int i = 0; i < 4; i++) addVertex(tessellator, icon, originX, originY, originZ, points[i], VERTICAL_UV[i]);
        for (int i = 3; i >= 0; i--)
            addVertex(tessellator, icon, originX, originY, originZ, points[i], VERTICAL_UV[i ^ 1]);
    }

    private static void horizontalRotated(Tessellator tessellator, IIcon icon, double originX, double originY,
        double originZ, Point a, Point b, Point c, Point d, Point pivot, Axis axis, double angle, int textureRotation) {
        // Corners run NW, NE, SE, SW. The down face's flipped V and opposite rotation
        // give it the same UV at each physical corner as the up face.
        Point[] points = { rotate(a, pivot, axis, angle), rotate(b, pivot, axis, angle), rotate(c, pivot, axis, angle),
            rotate(d, pivot, axis, angle) };
        double[][] uv = LegacyBlockModelRenderer.uvs(0, 0, 16, 16, textureRotation);
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < 4; i++) {
            int at = pass == 0 ? i : 3 - i;
            addVertex(tessellator, icon, originX, originY, originZ, points[at], uv[(4 - at) & 3]);
        }
    }

    private static void addVertex(Tessellator tessellator, IIcon icon, double originX, double originY, double originZ,
        Point point, double[] texture) {
        tessellator.addVertexWithUV(
            originX + point.x,
            originY + point.y,
            originZ + point.z,
            icon.getInterpolatedU(texture[0]),
            icon.getInterpolatedV(texture[1]));
    }

    private static Point rotate(Point point, Point pivot, Axis axis, double angleDegrees) {
        double angle = Math.toRadians(angleDegrees);
        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        double x = point.x - pivot.x;
        double y = point.y - pivot.y;
        double z = point.z - pivot.z;
        return switch (axis) {
            case X -> new Point(point.x, pivot.y + y * cos - z * sin, pivot.z + y * sin + z * cos);
            case Y -> new Point(pivot.x + x * cos + z * sin, point.y, pivot.z - x * sin + z * cos);
            case Z -> new Point(pivot.x + x * cos - y * sin, pivot.y + x * sin + y * cos, point.z);
        };
    }

    private static Point point(double x, double y, double z) {
        return new Point(x * PIXEL, y * PIXEL, z * PIXEL);
    }

    private enum Axis {
        X,
        Y,
        Z
    }

    private record Point(double x, double y, double z) {}
}
