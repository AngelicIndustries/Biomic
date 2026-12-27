package industries.angelic.biomic.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.biomic.content.block.BlockHangingMangrovePropagule;
import industries.angelic.biomic.content.block.BlockSporeBlossom;

/** Forge rendering of vanilla's ceiling spore blossom and age-aware hanging mangrove propagule models. */
public final class LushPlantRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;

    public LushPlantRenderer(int renderId) {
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
        render(tessellator, block, metadata, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
        GL11.glPopMatrix();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        render(tessellator, block, world.getBlockMetadata(x, y, z), x, y, z);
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

    private static void render(Tessellator tessellator, Block block, int metadata, double originX, double originY,
        double originZ) {
        if (block instanceof BlockSporeBlossom blossom) {
            for (var quad : LushPlantModels.BLOSSOM) {
                IIcon icon = quad.part() == LushPlantModels.Part.BASE ? blossom.getBaseIcon() : blossom.getFlowerIcon();
                quad.draw(tessellator, icon, originX, originY, originZ);
            }
        } else if (block instanceof BlockHangingMangrovePropagule propagule) {
            int age = BlockHangingMangrovePropagule.age(metadata);
            for (var quad : LushPlantModels.propagule(age)) {
                quad.draw(tessellator, propagule.getHangingIcon(), originX, originY, originZ);
            }
        }
    }
}
