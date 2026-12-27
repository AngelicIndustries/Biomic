package industries.angelic.biomic.content.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

import industries.angelic.biomic.content.block.AquaticVariantBlock;
import industries.angelic.biomic.content.block.BlockAquaticPlant;

/** Metadata-preserving item form shared by Biomic's compact aquatic block families. */
public final class ItemBlockAquaticVariant extends ItemBlock {

    private final AquaticVariantBlock variants;

    public ItemBlockAquaticVariant(Block block) {
        super(block);
        variants = (AquaticVariantBlock) block;
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName() + "." + variants.getVariantName(stack.getItemDamage());
    }

    /** Like lily pads, floating algae can be placed directly on open water from the shore. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!(variants instanceof BlockAquaticPlant plant) || !plant.isFloatingAlgae(stack.getItemDamage())
            || stack.stackSize == 0) return stack;
        MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return stack;
        int x = hit.blockX, y = hit.blockY, z = hit.blockZ;
        if (!BlockAquaticPlant.exposedSource(world, x, y, z) || !world.canMineBlock(player, x, y, z)
            || !player.canPlayerEdit(x, y, z, hit.sideHit, stack)) return stack;
        BlockSnapshot previous = BlockSnapshot.getBlockSnapshot(world, x, y, z);
        if (world.setBlock(x, y, z, plant, stack.getItemDamage(), 3)) {
            if (ForgeEventFactory.onPlayerBlockPlace(player, previous, ForgeDirection.UP)
                .isCanceled()) previous.restore(true, false);
            else if (!player.capabilities.isCreativeMode) stack.stackSize--;
        }
        return stack;
    }

    record WallPlacement(int species, boolean dead) {}

    static WallPlacement wallPlacement(int metadata, int side) {
        return side >= 2 && side <= 5 && metadata >= 0 && metadata < 10 ? new WallPlacement(metadata % 5, metadata >= 5)
            : null;
    }

    /** Modern fans share one item between floor and wall models. Only horizontal use takes this new path. */
    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (!(variants instanceof BlockAquaticPlant plant) || plant.getKind() != BlockAquaticPlant.Kind.CORAL_FAN
            || side < 2
            || side > 5) return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
        var placement = wallPlacement(stack.getItemDamage(), side);
        if (placement == null || stack.stackSize <= 0 || !world.blockExists(x, y, z)) return false;
        Block clicked = world.getBlock(x, y, z);
        if (!clicked.isReplaceable(world, x, y, z)) {
            var direction = ForgeDirection.getOrientation(side);
            x += direction.offsetX;
            y += direction.offsetY;
            z += direction.offsetZ;
        }
        if (!player.canPlayerEdit(x, y, z, side, stack) || !world.canMineBlock(player, x, y, z)) return false;
        if (!ItemBlockCoralWallFan.place(placement.species(), placement.dead(), stack, player, world, x, y, z, side))
            return false;
        var placed = world.getBlock(x, y, z);
        world.playSoundEffect(
            x + .5,
            y + .5,
            z + .5,
            placed.stepSound.func_150496_b(),
            (placed.stepSound.getVolume() + 1) / 2,
            placed.stepSound.getPitch() * .8F);
        stack.stackSize--;
        return true;
    }
}
