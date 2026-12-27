package industries.angelic.biomic.content.block;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.biomic.Biomic;
import industries.angelic.biomic.client.BiomicRenderIds;
import industries.angelic.biomic.content.RuDecorationPaletteMetadata;

/** The duskmelon selects by crop age. Cobalt roots select by position, with no metadata change. */
public final class BlockRuModelPlant extends BlockRuPlant {

    private final boolean melon;
    private IIcon[] sprites;
    private IIcon leaf;

    public BlockRuModelPlant(String name, String texture, int light, boolean melon) {
        super(name, texture, light);
        this.melon = melon;
    }

    @Override
    public int getRenderType() {
        return BiomicRenderIds.RU_VARIANT_PLANT;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        String prefix = Biomic.MODID + ":ru_variants/";
        if (melon) {
            sprites = new IIcon[] { blockIcon, register.registerIcon(prefix + "duskmelon_stage1"),
                register.registerIcon(prefix + "duskmelon_stage2") };
            leaf = register.registerIcon(prefix + "dusk_leaf");
        } else {
            sprites = new IIcon[] { blockIcon, register.registerIcon(prefix + "cobalt_roots_2") };
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        return melon ? sprites[RuDecorationPaletteMetadata.duskmelonAge(metadata)] : blockIcon;
    }

    @SideOnly(Side.CLIENT)
    public IIcon worldIcon(int metadata, int x, int y, int z) {
        return melon ? getIcon(0, metadata)
            : sprites[RuDecorationPaletteMetadata.modelVariant(x, y, z, sprites.length)];
    }

    @SideOnly(Side.CLIENT)
    public IIcon duskLeaf() {
        return leaf;
    }
}
