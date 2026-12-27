package industries.angelic.biomic.core;

import com.gtnewhorizon.gtnhmixins.builders.ITargetMod;
import com.gtnewhorizon.gtnhmixins.builders.TargetModBuilder;

/** Optional targets of the late mixins. */
public enum TargetMod implements ITargetMod {

    ANGELICA(new TargetModBuilder().setModId("angelica")),
    /** Found by class too, as some builds use the mod ID biomesoplenty. */
    BIOMES_O_PLENTY(new TargetModBuilder().setModId("BiomesOPlenty")
        .setTargetClass("biomesoplenty.api.biome.BOPBiomeDecorator")),
    DISTANT_HORIZONS(new TargetModBuilder().setModId("distanthorizons")),
    DYNAMIC_SURROUNDINGS(new TargetModBuilder().setModId("dsurround")),
    ET_FUTURUM(new TargetModBuilder().setModId("etfuturum")),
    NETHERLICIOUS(new TargetModBuilder().setModId("netherlicious")),
    PLANT_MEGA_PACK(new TargetModBuilder().setModId("plantmegapack")),
    SALTY_MOD(new TargetModBuilder().setModId("saltymod")),
    /** Found by class too, as some builds use the mod ID villagenames. */
    VILLAGE_NAMES(new TargetModBuilder().setModId("VillageNames")
        .setTargetClass("astrotibs.villagenames.village.StructureVillageVN"));

    private final TargetModBuilder builder;

    TargetMod(TargetModBuilder builder) {
        this.builder = builder;
    }

    @Override
    public TargetModBuilder getBuilder() {
        return builder;
    }
}
