package industries.angelic.biomic.content.ports;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.biomic.Biomic;
import industries.angelic.biomic.client.BiomicRenderIds;

/** Keep the four saved vine bits. The two horizontal surfaces are inferred from their supports. */
public class BlockWallLichen extends BlockVine {

    public static final int SOUTH = 1, WEST = 2, NORTH = 4, EAST = 8, FLOOR = 16, CEILING = 32;
    private final String texture;
    @SideOnly(Side.CLIENT)
    private IIcon extra;
    @SideOnly(Side.CLIENT)
    private IIcon horizontal;

    BlockWallLichen(String name, String texture) {
        this.texture = Biomic.MODID + ":" + texture;
        setBlockName(Biomic.MODID + "." + name);
        setHardness(0.2F);
        setStepSound(soundTypeGrass);
        setTickRandomly(false);
    }

    @Override
    public int getRenderType() {
        return BiomicRenderIds.CAVE_LICHEN;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {}

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        if (side == 1) return supportsFloor(world, x, y, z);
        if (side == 0) return world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN, false);
        return super.canPlaceBlockOnSide(world, x, y, z, side);
    }

    protected boolean supportsFloor(IBlockAccess world, int x, int y, int z) {
        return world.isSideSolid(x, y - 1, z, ForgeDirection.UP, false);
    }

    public int faces(IBlockAccess world, int x, int y, int z) {
        int faces = world.getBlockMetadata(x, y, z);
        if (supportsFloor(world, x, y, z)) faces |= FLOOR;
        if (world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN, false)) faces |= CEILING;
        return faces;
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return faces(world, x, y, z) != 0;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote) return;
        int old = world.getBlockMetadata(x, y, z);
        int faces = faces(world, x, y, z);
        if ((faces & SOUTH) != 0 && !canPlaceBlockOnSide(world, x, y, z, 2)) faces &= ~SOUTH;
        if ((faces & NORTH) != 0 && !canPlaceBlockOnSide(world, x, y, z, 3)) faces &= ~NORTH;
        if ((faces & EAST) != 0 && !canPlaceBlockOnSide(world, x, y, z, 4)) faces &= ~EAST;
        if ((faces & WEST) != 0 && !canPlaceBlockOnSide(world, x, y, z, 5)) faces &= ~WEST;
        if (faces == 0) {
            dropBlockAsItem(world, x, y, z, old, 0);
            world.setBlockToAir(x, y, z);
        } else if ((faces & 15) != old) world.setBlockMetadataWithNotify(x, y, z, faces & 15, 2);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float t = this == PortBlocks.COBBLESTONE_LICHEN ? 1F / 16 : 2F / 16;
        switch (faces(world, x, y, z)) {
            case SOUTH -> setBlockBounds(0, 0, 1 - t, 1, 1, 1);
            case WEST -> setBlockBounds(0, 0, 0, t, 1, 1);
            case NORTH -> setBlockBounds(0, 0, 0, 1, 1, t);
            case EAST -> setBlockBounds(1 - t, 0, 0, 1, 1, 1);
            case FLOOR -> setBlockBounds(0, 0, 0, 1, t, 1);
            case CEILING -> setBlockBounds(0, this instanceof BlockFloorLichen ? 0 : 1 - t, 0, 1, 1, 1);
            default -> setBlockBounds(0, 0, 0, 1, 1, 1);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBlockColor() {
        return 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int metadata) {
        return 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return 0xFFFFFF;
    }

    @SideOnly(Side.CLIENT)
    public IIcon cobbleFace(int face) {
        return switch (face) {
            case NORTH, EAST -> blockIcon;
            case SOUTH, WEST -> extra;
            default -> horizontal;
        };
    }

    @SideOnly(Side.CLIENT)
    public IIcon upperLayer() {
        return extra;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(texture);
        if (this == PortBlocks.COBBLESTONE_LICHEN) {
            extra = register.registerIcon(texture + "_south_west");
            horizontal = register.registerIcon(texture + "_horizontal");
        } else extra = register.registerIcon(texture + "_raised");
    }
}
