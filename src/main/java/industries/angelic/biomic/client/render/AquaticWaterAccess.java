package industries.angelic.biomic.client.render;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import industries.angelic.biomic.content.block.BlockAquaticPlant;

/** Fluid-only rendering view: plant species/count metadata must never become flowing-water levels. */
public final class AquaticWaterAccess implements IBlockAccess {

    private final IBlockAccess delegate;

    AquaticWaterAccess(IBlockAccess delegate) {
        this.delegate = delegate;
    }

    public static IBlockAccess forFlow(IBlockAccess world, Material material) {
        return material == Material.water && !(world instanceof AquaticWaterAccess) ? new AquaticWaterAccess(world)
            : world;
    }

    public static int fluidLevel(IBlockAccess world, int x, int y, int z, int metadata) {
        return metadata != 0 && aquatic(world.getBlock(x, y, z)) ? 0 : metadata;
    }

    private static boolean aquatic(Block block) {
        return block instanceof BlockAquaticPlant
            || industries.angelic.biomic.compat.flora.NativeMarineBlocks.isWaterPlant(block)
            || block instanceof industries.angelic.biomic.content.block.WaterloggedRenderPlant wet
                && wet.containsSourceWater()
            || block instanceof industries.angelic.biomic.content.block.BlockRuCaveModel cave && cave.isWaterlogged();
    }

    public Block getBlock(int x, int y, int z) {
        Block block = delegate.getBlock(x, y, z);
        return aquatic(block) ? Blocks.water : block;
    }

    public int getBlockMetadata(int x, int y, int z) {
        return fluidLevel(delegate, x, y, z, delegate.getBlockMetadata(x, y, z));
    }

    public TileEntity getTileEntity(int x, int y, int z) {
        return delegate.getTileEntity(x, y, z);
    }

    public int getLightBrightnessForSkyBlocks(int x, int y, int z, int light) {
        return delegate.getLightBrightnessForSkyBlocks(x, y, z, light);
    }

    public int isBlockProvidingPowerTo(int x, int y, int z, int direction) {
        return delegate.isBlockProvidingPowerTo(x, y, z, direction);
    }

    public boolean isAirBlock(int x, int y, int z) {
        return delegate.isAirBlock(x, y, z);
    }

    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return delegate.getBiomeGenForCoords(x, z);
    }

    public int getHeight() {
        return delegate.getHeight();
    }

    public boolean extendedLevelsInChunkCache() {
        return delegate.extendedLevelsInChunkCache();
    }

    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean fallback) {
        return !aquatic(delegate.getBlock(x, y, z)) && delegate.isSideSolid(x, y, z, side, fallback);
    }
}
