package industries.angelic.biomic.client.render;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Axis;
import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Face;
import industries.angelic.biomic.content.block.BlockSculkFlora;
import industries.angelic.biomic.content.block.BlockSculkVein;

/** Faithful legacy renderer for the vanilla sensor, shrieker, and six-face sculk-vein models. */
public final class SculkRenderer implements ISimpleBlockRenderingHandler {

    private static final double PIXEL = 1.0D / 16.0D;
    static final List<Quad> SENSOR = flora(true);
    static final List<Quad> SHRIEKER = flora(false);
    static final List<Quad> VEINS = veins();

    private final int renderId;

    public SculkRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        Tessellator tessellator = Tessellator.instance;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        if (block instanceof BlockSculkVein vein) {
            renderVein(tessellator, vein.getVeinIcon(), 63, 0, 0, 0);
        } else {
            renderFlora(tessellator, (BlockSculkFlora) block, 0.0D, 0.0D, 0.0D);
        }
        tessellator.draw();
        GL11.glPopMatrix();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        if (block instanceof industries.angelic.biomic.content.block.BlockWetSculkVein
            && net.minecraftforge.client.ForgeHooksClient.getWorldRenderPass() == 1) {
            return AquaticPlantRenderer.renderWater(world, x, y, z, renderer);
        }
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        if (block instanceof BlockSculkVein vein) {
            renderVein(tessellator, vein.getVeinIcon(), vein.faceMask(world.getBlockMetadata(x, y, z)), x, y, z);
        } else {
            renderFlora(tessellator, (BlockSculkFlora) block, x, y, z);
        }
        return true;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }

    private static void renderFlora(Tessellator tessellator, BlockSculkFlora block, double x, double y, double z) {
        List<Quad> model = block.getKind() == BlockSculkFlora.Kind.SENSOR ? SENSOR : SHRIEKER;
        for (Quad quad : model) {
            IIcon icon = switch (quad.texture) {
                case BOTTOM -> block.getBottomIcon();
                case SIDE -> block.getSideIcon();
                case TOP -> block.getTopIcon();
                case DETAIL -> block.getDetailIcon();
                default -> throw new AssertionError(quad.texture);
            };
            quad.draw(tessellator, icon, x, y, z);
        }
    }

    private static void renderVein(Tessellator tessellator, IIcon icon, int mask, int x, int y, int z) {
        // The vanilla multipart model uses every plane when no direction is set.
        for (Quad quad : VEINS) {
            if (mask == 0 || (mask & quad.mask) != 0) quad.draw(tessellator, icon, x, y, z);
        }
    }

    private static List<Quad> flora(boolean sensor) {
        List<Quad> model = new ArrayList<>();
        model.add(face(Texture.BOTTOM, Face.DOWN, 0, 0, 0, 16, 8, 16, 0, 0, 16, 16));
        model.add(face(sensor ? Texture.TOP : Texture.DETAIL, Face.UP, 0, 0, 0, 16, 8, 16, 0, 0, 16, 16));
        for (Face side : new Face[] { Face.NORTH, Face.EAST, Face.SOUTH, Face.WEST }) {
            model.add(face(Texture.SIDE, side, 0, 0, 0, 16, 8, 16, 0, 8, 16, 16));
        }
        if (sensor) {
            tendril(model, 3, 3, 45);
            tendril(model, 13, 3, -45);
            tendril(model, 13, 13, 45);
            tendril(model, 3, 13, -45);
        } else {
            // The hollow crown has a second skin inset 0.02 model pixels on the inside.
            model.add(face(Texture.TOP, Face.UP, 1, 8, 1, 15, 15, 15, 1, 1, 15, 15));
            model.add(face(Texture.TOP, Face.DOWN, 1, 14.98, 1, 15, 14.98, 15, 1, 1, 15, 15));
            for (Face side : new Face[] { Face.NORTH, Face.EAST, Face.SOUTH, Face.WEST }) {
                model.add(face(Texture.SIDE, side, 1, 8, 1, 15, 15, 15, 1, 1, 15, 8));
            }
            model.add(face(Texture.SIDE, Face.NORTH, 1, 8, 14.98, 15, 15, 14.98, 1, 1, 15, 8));
            model.add(face(Texture.SIDE, Face.SOUTH, 1, 8, 1.02, 15, 15, 1.02, 1, 1, 15, 8));
            model.add(face(Texture.SIDE, Face.WEST, 14.98, 8, 1, 14.98, 15, 15, 1, 1, 15, 8));
            model.add(face(Texture.SIDE, Face.EAST, 1.02, 8, 1, 1.02, 15, 15, 1, 1, 15, 8));
        }
        return List.copyOf(model);
    }

    private static void tendril(List<Quad> model, int x, int z, int angle) {
        for (Face face : new Face[] { Face.NORTH, Face.SOUTH }) {
            // Opposite U bounds keep the same texel at each vertex on both sides of a tendril.
            boolean reverse = (x == 13) == (face == Face.NORTH);
            double[][] vertices = LegacyBlockModelRenderer
                .vertices(x - 4, 8, z, x + 4, 16, z, face, Axis.Y, angle, x, 12, z, false, 0);
            double[][] uv = LegacyBlockModelRenderer.uvs(reverse ? 12 : 4, 8, reverse ? 4 : 12, 16, 0);
            model.add(new Quad(Texture.DETAIL, vertices, uv, 0));
        }
    }

    private static List<Quad> veins() {
        List<Quad> model = new ArrayList<>();
        // Face order matches BlockSculkVein.faceMask. Bake each rotated plane with world-aligned UVs.
        for (Face direction : Face.values()) {
            int x = direction == Face.UP ? 270 : direction == Face.DOWN ? 90 : 0;
            int y = switch (direction) {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            for (Face face : new Face[] { Face.NORTH, Face.SOUTH }) {
                double[][] vertices = LegacyBlockModelRenderer
                    .vertices(0, 0, .1, 16, 16, .1, face, Axis.NONE, 0, 0, 0, 0, false, x, y);
                double[][] uv = LegacyBlockModelRenderer
                    .lockedUvs(vertices, LegacyBlockModelRenderer.facing(vertices), new double[] { 0, 0, 16, 16 }, 0);
                model.add(new Quad(Texture.VEIN, vertices, uv, 1 << direction.ordinal()));
            }
        }
        return List.copyOf(model);
    }

    private static Quad face(Texture texture, Face face, double x0, double y0, double z0, double x1, double y1,
        double z1, double u0, double v0, double u1, double v1) {
        double[][] vertices = LegacyBlockModelRenderer
            .vertices(x0, y0, z0, x1, y1, z1, face, Axis.NONE, 0, 0, 0, 0, false, 0);
        return new Quad(texture, vertices, LegacyBlockModelRenderer.uvs(u0, v0, u1, v1, 0), 0);
    }

    enum Texture {
        BOTTOM,
        SIDE,
        TOP,
        DETAIL,
        VEIN
    }

    record Quad(Texture texture, double[][] vertices, double[][] uv, int mask) {

        void draw(Tessellator tessellator, IIcon icon, double x, double y, double z) {
            for (int i = 0; i < 4; i++) {
                tessellator.addVertexWithUV(
                    x + vertices[i][0] * PIXEL,
                    y + vertices[i][1] * PIXEL,
                    z + vertices[i][2] * PIXEL,
                    icon.getInterpolatedU(uv[i][0]),
                    icon.getInterpolatedV(uv[i][1]));
            }
        }
    }
}
