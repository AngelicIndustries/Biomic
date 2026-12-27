package industries.angelic.biomic.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import industries.angelic.biomic.content.block.BlockBigDripleaf;
import industries.angelic.biomic.content.block.BlockSmallDripleaf;

/** Forge 1.7 rendering of the five vanilla dripleaf model parts referenced by Origen. */
public final class DripleafRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;

    public DripleafRenderer(int renderId) {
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
        // The small dripleaf item shows its leafy crown, not the bare stem below it.
        if (block instanceof BlockSmallDripleaf) metadata |= BlockSmallDripleaf.UPPER_BIT;
        render(tessellator, block, metadata, 0.0D, 0.0D, 0.0D);
        tessellator.draw();
        GL11.glPopMatrix();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        if (block instanceof industries.angelic.biomic.content.block.WaterloggedRenderPlant wet
            && wet.containsSourceWater()
            && net.minecraftforge.client.ForgeHooksClient.getWorldRenderPass() == 1)
            return AquaticPlantRenderer.renderWater(world, x, y, z, renderer);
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
        if (block instanceof BlockBigDripleaf dripleaf) {
            for (var quad : LushPlantModels.dripleaf(true, !dripleaf.isStem(), metadata)) {
                IIcon icon = switch (quad.part()) {
                    case TOP -> dripleaf.getTopIcon();
                    case TIP -> dripleaf.getTipIcon();
                    case SIDE -> dripleaf.getSideIcon();
                    case STEM -> dripleaf.getStemIcon();
                    default -> throw new AssertionError(quad.part());
                };
                quad.draw(tessellator, icon, originX, originY, originZ);
            }
        } else if (block instanceof BlockSmallDripleaf dripleaf) {
            boolean upper = BlockSmallDripleaf.isUpper(metadata);
            for (var quad : LushPlantModels.dripleaf(false, upper, metadata)) {
                IIcon icon = switch (quad.part()) {
                    case TOP -> dripleaf.getTopIcon();
                    case SIDE -> dripleaf.getSideIcon();
                    case STEM -> dripleaf.getStemIcon(upper);
                    default -> throw new AssertionError(quad.part());
                };
                quad.draw(tessellator, icon, originX, originY, originZ);
            }
        }
    }
}
