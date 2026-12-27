package industries.angelic.biomic.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Axis;
import industries.angelic.biomic.client.render.LegacyBlockModelRenderer.Face;
import industries.angelic.biomic.content.block.BlockRuModelPlant;

/** Weighted cobalt roots and the tilted rosette shared by duskmelon and lower dusktrap models. */
public final class RuVariantPlantRenderer implements ISimpleBlockRenderingHandler {

    private final int id;

    public RuVariantPlantRenderer(int id) {
        this.id = id;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return id;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        BlockRuModelPlant plant = (BlockRuModelPlant) block;
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1, 1, 1);
        renderer.drawCrossedSquares(plant.worldIcon(world.getBlockMetadata(x, y, z), x, y, z), x, y, z, 1.0F);
        if (plant.duskLeaf() != null) renderDuskLeaves(tessellator, plant.duskLeaf(), x, y, z);
        return true;
    }

    static void renderDuskLeaves(Tessellator tessellator, IIcon icon, int x, int y, int z) {
        // Rotate one two-sided south leaf around the stalk. The underside needs its own UV rotation.
        for (int rotation = 0; rotation < 360; rotation += 90) {
            LegacyBlockModelRenderer.face(
                tessellator,
                icon,
                x,
                y,
                z,
                .8,
                0,
                8,
                15.2,
                0,
                24,
                Face.UP,
                0,
                16,
                16,
                0,
                0,
                Axis.X,
                -22.5,
                8,
                0,
                8,
                false,
                rotation);
            LegacyBlockModelRenderer.face(
                tessellator,
                icon,
                x,
                y,
                z,
                .8,
                0,
                8,
                15.2,
                0,
                24,
                Face.DOWN,
                0,
                16,
                16,
                0,
                180,
                Axis.X,
                -22.5,
                8,
                0,
                8,
                false,
                rotation);
        }
    }
}
