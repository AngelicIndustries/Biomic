package industries.angelic.biomic.content.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import industries.angelic.biomic.content.block.BlockSmallDripleaf;

/** Places the stem and its crown together, the leaf facing the player like vanilla's. */
public final class ItemBlockSmallDripleaf extends ItemBlock {

    public ItemBlockSmallDripleaf(Block block) {
        super(block);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        return BlockSmallDripleaf.placePair(world, x, y, z, facingToward(player));
    }

    /** Metadata facing (south 0, west 1, north 2, east 3) opposite to where the player looks. */
    static int facingToward(EntityPlayer player) {
        int looking = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        return (looking + 2) & 3;
    }
}
