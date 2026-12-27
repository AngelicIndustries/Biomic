package industries.angelic.biomic.content.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.biomic.Biomic;
import industries.angelic.biomic.content.BiomicDripleafBlocks;

/** Two-block small dripleaf; low metadata bits store facing and bit two stores the upper half. */
public final class BlockSmallDripleaf extends BlockDripleafBase {

    public static final int UPPER_BIT = 4;

    private IIcon topIcon;
    private IIcon sideIcon;
    private IIcon lowerStemIcon;
    private IIcon upperStemIcon;

    public BlockSmallDripleaf() {
        this(false);
    }

    public BlockSmallDripleaf(boolean waterlogged) {
        super(waterlogged);
        setBlockName(Biomic.MODID + (waterlogged ? ".wet_small_dripleaf" : ".small_dripleaf"));
        setBlockTextureName(Biomic.MODID + ":small_dripleaf_top");
        if (waterlogged) setCreativeTab(null);
    }

    public static boolean isUpper(int metadata) {
        return (metadata & UPPER_BIT) != 0;
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        int metadata = world.getBlockMetadata(x, y, z);
        if (isUpper(metadata)) {
            if (!isWaterlogged() && world.getBlock(x, y - 1, z) == this)
                return !isUpper(world.getBlockMetadata(x, y - 1, z));
            return world.getBlock(x, y - 1, z) instanceof BlockSmallDripleaf
                && !isUpper(world.getBlockMetadata(x, y - 1, z))
                && (world.getBlockMetadata(x, y - 1, z) & 3) == (metadata & 3);
        }
        // Like vanilla's double plant, the stem needs its crown; two dry halves may differ in facing.
        Block above = world.getBlock(x, y + 1, z);
        int aboveMetadata = world.getBlockMetadata(x, y + 1, z);
        if (!(above instanceof BlockSmallDripleaf && isUpper(aboveMetadata)
            && (above == this && !isWaterlogged() || (aboveMetadata & 3) == (metadata & 3)))) return false;
        return hasPlantableFloor(world, x, y, z);
    }

    /** The item's spot: a plantable floor and room for the crown above. */
    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        if (y + 1 >= world.getHeight() || !hasPlantableFloor(world, x, y, z)) return false;
        Block above = world.getBlock(x, y + 1, z);
        return above.getMaterial() != Material.lava && above.isReplaceable(world, x, y + 1, z);
    }

    /**
     * Places both halves facing {@code facing}. A half placed into still source water becomes its wet
     * variant, as vanilla waterlogs it; that water was already there, so none is made.
     */
    public static boolean placePair(World world, int x, int y, int z, int facing) {
        Block lower = isSource(world, x, y, z) ? BiomicDripleafBlocks.WET_SMALL_DRIPLEAF
            : BiomicDripleafBlocks.SMALL_DRIPLEAF;
        Block upper = isSource(world, x, y + 1, z) ? BiomicDripleafBlocks.WET_SMALL_DRIPLEAF
            : BiomicDripleafBlocks.SMALL_DRIPLEAF;
        facing &= 3;
        // The crown goes in quietly first so the stem never sees itself without one.
        if (!world.setBlock(x, y + 1, z, upper, facing | UPPER_BIT, 2)) return false;
        if (!world.setBlock(x, y, z, lower, facing, 3)) {
            world.setBlockToAir(x, y + 1, z);
            return false;
        }
        world.notifyBlockChange(x, y + 1, z, upper);
        return true;
    }

    private static boolean isSource(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return (block == Blocks.water || block == Blocks.flowing_water) && world.getBlockMetadata(x, y, z) == 0;
    }

    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int metadata, EntityPlayer player) {
        // A creative player breaking the crown must not make the stem drop an item.
        if (isUpper(metadata) && player != null
            && player.capabilities.isCreativeMode
            && world.getBlock(x, y - 1, z) instanceof BlockSmallDripleaf stem
            && !isUpper(world.getBlockMetadata(x, y - 1, z)))
            world.setBlock(x, y - 1, z, stem.isWaterlogged() ? Blocks.water : Blocks.air, 0, 2);
        super.onBlockHarvested(world, x, y, z, metadata, player);
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        return isUpper(metadata) ? noDrop() : Item.getItemFromBlock(BiomicDripleafBlocks.SMALL_DRIPLEAF);
    }

    @Override
    public int damageDropped(int metadata) {
        return 0;
    }

    @Override
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(BiomicDripleafBlocks.SMALL_DRIPLEAF);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        topIcon = register.registerIcon(Biomic.MODID + ":small_dripleaf_top");
        sideIcon = register.registerIcon(Biomic.MODID + ":small_dripleaf_side");
        lowerStemIcon = register.registerIcon(Biomic.MODID + ":small_dripleaf_stem_bottom");
        upperStemIcon = register.registerIcon(Biomic.MODID + ":small_dripleaf_stem_top");
        blockIcon = topIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getTopIcon() {
        return topIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getSideIcon() {
        return sideIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon getStemIcon(boolean upper) {
        return upper ? upperStemIcon : lowerStemIcon;
    }
}
