package industries.angelic.biomic.client.render;

import static industries.angelic.biomic.content.ports.BlockWallLichen.CEILING;
import static industries.angelic.biomic.content.ports.BlockWallLichen.EAST;
import static industries.angelic.biomic.content.ports.BlockWallLichen.FLOOR;
import static industries.angelic.biomic.content.ports.BlockWallLichen.NORTH;
import static industries.angelic.biomic.content.ports.BlockWallLichen.SOUTH;
import static industries.angelic.biomic.content.ports.BlockWallLichen.WEST;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.biomic.content.ports.BlockFloorLichen;
import industries.angelic.biomic.content.ports.BlockWallLichen;
import industries.angelic.biomic.content.ports.PortBlocks;

/** Lichens lie parallel to their support. Reindeer lichen hangs from ceilings in four curtains. */
public final class CaveLichenRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;

    public CaveLichenRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        BlockWallLichen lichen = (BlockWallLichen) block;
        int faces = lichen.faces(world, x, y, z);
        Tessellator tess = Tessellator.instance;
        tess.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tess.setColorOpaque_F(1, 1, 1);
        IIcon override = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : null;
        IIcon base = override == null ? block.getIcon(0, 0) : override;
        for (int face = 1; face <= CEILING; face <<= 1) {
            if ((faces & face) == 0) continue;
            if (block == PortBlocks.COBBLESTONE_LICHEN) {
                plane(tess, x, y, z, face, .1, override == null ? lichen.cobbleFace(face) : override, false);
            } else if (face == CEILING && block instanceof BlockFloorLichen reindeer) {
                plane(tess, x, y, z, FLOOR, 15, base, false);
                IIcon hanging = override == null ? reindeer.hanging() : override;
                for (int i = 3; i <= 13; i += 10) {
                    plane(tess, x, y, z, NORTH, i, hanging, true);
                    plane(tess, x, y, z, EAST, i, hanging, true);
                }
            } else {
                plane(tess, x, y, z, face, 1, base, false);
                plane(tess, x, y, z, face, 2, override == null ? lichen.upperLayer() : override, false);
            }
        }
        return faces != 0;
    }

    private static void plane(Tessellator tess, int x, int y, int z, int face, double pixels, IIcon icon,
        boolean curtain) {
        double depth = pixels / 16;
        for (int i = 0; i < 8; i++) {
            int corner = i < 4 ? i : 7 - i;
            double u = ((corner >= 2) ^ (curtain && i >= 4)) ? icon.getMaxU() : icon.getMinU();
            double v = corner == 1 || corner == 2 ? icon.getMaxV() : icon.getMinV();
            double lo = pixels == .1 ? -.02 / 16 : 0;
            double a = corner >= 2 ? 1 - lo : lo;
            double b = corner == 1 || corner == 2 ? 1 - lo : lo;
            switch (face) {
                case FLOOR -> tess.addVertexWithUV(x + a, y + depth, z + b, u, v);
                case CEILING -> tess.addVertexWithUV(x + a, y + 1 - depth, z + 1 - b, u, v);
                case NORTH -> tess.addVertexWithUV(x + a, y + 1 - b, z + depth, u, v);
                case EAST -> tess.addVertexWithUV(x + 1 - depth, y + 1 - b, z + a, u, v);
                case SOUTH -> tess.addVertexWithUV(x + 1 - a, y + 1 - b, z + 1 - depth, u, v);
                case WEST -> tess.addVertexWithUV(x + depth, y + 1 - b, z + 1 - a, u, v);
            }
        }
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }
}
