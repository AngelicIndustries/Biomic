package industries.angelic.biomic.content.ports;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.biomic.Biomic;

/** Reindeer lichen. Metadata zero still covers the ground in existing worlds. */
public final class BlockFloorLichen extends BlockWallLichen {

    @SideOnly(Side.CLIENT)
    private IIcon hanging;

    BlockFloorLichen(String name, String texture) {
        super(name, texture);
        setHardness(0.0F);
    }

    @Override
    protected boolean supportsFloor(IBlockAccess world, int x, int y, int z) {
        Material material = world.getBlock(x, y - 1, z)
            .getMaterial();
        return (material == Material.rock || material == Material.ground
            || material == Material.grass
            || material == Material.sand
            || material == Material.craftedSnow) && super.supportsFloor(world, x, y, z);
    }

    @Override
    public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
        return false;
    }

    @Override
    public int quantityDropped(Random random) {
        return 1;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(this);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        hanging = register.registerIcon(Biomic.MODID + ":ports/tfc_reindeer_lichen_hanging");
    }

    @SideOnly(Side.CLIENT)
    public IIcon hanging() {
        return hanging;
    }
}
