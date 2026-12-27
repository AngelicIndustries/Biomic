package industries.angelic.biomic.core;

import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.builders.IBaseTransformer.Phase;
import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

public enum Mixins implements IMixins {

    WORLD_GENERATION(
        new MixinBuilder("Native features, the Biomic Nether, deferred and foreign chunk generation, and water")
            .setPhase(Phase.EARLY)
            .addCommonMixins(
                "minecraft.MixinWorldNativeFeatureCapture",
                "minecraft.MixinWorldProviderBiomicNether",
                "minecraft.MixinWorldServerBiomicNether",
                "minecraft.MixinChunkProviderServerNetherGeneration",
                "minecraft.MixinChunkProviderServerForeignGeneration",
                "minecraft.MixinChunkProviderServerDeferredGeneration",
                "minecraft.MixinChunkProviderServerGenerating",
                "minecraft.MixinGameRegistryForeignGenerators",
                "minecraft.MixinChunkIOExecutorDeferredDrop",
                "minecraft.MixinWorldDeferredActiveChunks",
                "minecraft.MixinWorldNetherForeignBlocks",
                "minecraft.MixinWetMangroveSourceWater",
                "minecraft.MixinRetainedPlantWaterDecay")),
    VILLAGES(new MixinBuilder("Village size, ground, spacing and climate").setPhase(Phase.EARLY)
        .addCommonMixins(
            "minecraft.MixinStructureVillagePiecesRadius",
            "minecraft.MixinVillagerRegistryOrder",
            "minecraft.MixinWorldVillageGround",
            "minecraft.MixinWorldTallClimate",
            "minecraft.MixinStructureStartVillage",
            "minecraft.MixinStructureComponentSpacing",
            "minecraft.MixinVillagePathSpacing")),
    STRUCTURES(new MixinBuilder("Structure accessors and box-confined structure writes").setPhase(Phase.EARLY)
        .addCommonMixins(
            "minecraft.AccessorChunk",
            "minecraft.AccessorNBTTagList",
            "minecraft.AccessorMineshaftCorridor",
            "minecraft.AccessorStructureComponent",
            "minecraft.AccessorScatteredFeature",
            "minecraft.MixinChunk")),
    FENCES(new MixinBuilder("Fences join each other and gates as in modern Minecraft").setPhase(Phase.EARLY)
        .addCommonMixins("minecraft.MixinBlockFenceConnect")),
    CLIENT(new MixinBuilder("Signs, Alpha grass, water surfaces and biome colors").setPhase(Phase.EARLY)
        .addClientMixins(
            "minecraft.MixinGuiEditSignWoodSign",
            "minecraft.MixinBlockGrassAlphaRendering",
            "minecraft.MixinRenderBlocksAquaticWater",
            "minecraft.MixinChunkCacheBiomes",
            "minecraft.MixinVanillaBiomeColors",
            "minecraft.MixinEntityRendererTallClimate",
            "minecraft.MixinBiomeTallColors")),
    DISTANT_HORIZONS(new MixinBuilder("Build Distant Horizons previews from Biomic terrain").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.DISTANT_HORIZONS)
        .addCommonMixins(
            "distanthorizons.MixinDhWorldGenerator",
            "distanthorizons.MixinFullDataUpdaterV2",
            "distanthorizons.AccessorFullDataSourceProvider",
            "distanthorizons.MixinGeneratedFullDataSourceProvider")),
    ET_FUTURUM(new MixinBuilder("Et Futurum's cave vines, Nether ambience, world generation and pink petals")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .addCommonMixins(
            "etfuturum.MixinNativeCaveVineRandom",
            "etfuturum.MixinEtFuturumWorldGenerator",
            "etfuturum.MixinEtFuturumLateWorldGenerator",
            "etfuturum.MixinWorldEventHandler")
        .addClientMixins("etfuturum.MixinEtFuturumNetherAmbience", "etfuturum.MixinBlockPinkPetalsRenderer")),
    BIOMES_O_PLENTY(new MixinBuilder("Biomes O' Plenty's features and coral").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BIOMES_O_PLENTY)
        .addCommonMixins(
            "biomesoplenty.MixinBopWaspHiveRandom",
            "biomesoplenty.MixinBopWeightedRandom",
            "biomesoplenty.MixinBopWeightedOrder")
        .addClientMixins("biomesoplenty.MixinNativeCoralPass")),
    VILLAGE_NAMES(new MixinBuilder("Village Names' villages and monuments").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.VILLAGE_NAMES)
        .addCommonMixins(
            "villagenames.MixinVillageNamesRadius",
            "villagenames.MixinVillageNamesGround",
            "villagenames.MixinVillageNamesStyle",
            "villagenames.MixinVillageNamesSpacing",
            "villagenames.MixinVillageNamesMonumentStart",
            "villagenames.MixinVillageNamesMonumentBuilding",
            "villagenames.MixinVillageNamesMonumentWater",
            "villagenames.MixinVillageNamesElderHeight")),
    NETHERLICIOUS(new MixinBuilder("Netherlicious' portal blocks and ambience").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NETHERLICIOUS)
        .addCommonMixins("netherlicious.MixinNetherliciousPortalBlocks")
        .addClientMixins(
            "netherlicious.MixinNetherliciousAmbience",
            "netherlicious.MixinNetherliciousMood",
            "netherlicious.MixinNetherliciousMusic")),
    PLANT_MEGA_PACK(new MixinBuilder("Plant Mega Pack's native plants").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PLANT_MEGA_PACK)
        .addCommonMixins("plantmegapack.MixinPmpNativeTerminalRandom")),
    SALTY_MOD(new MixinBuilder("Salty Mod's marsh reeds").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SALTY_MOD)
        .addClientMixins(
            "saltymod.MixinMarshReedsBottomPass",
            "saltymod.MixinMarshReedsTopPass",
            "saltymod.MixinMarshReedsRenderer",
            "saltymod.AccessorMarshReedsBottom",
            "saltymod.AccessorMarshReedsTop")),
    ANGELICA(new MixinBuilder("Angelica's biome colors, shader materials and render passes").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ANGELICA)
        .addClientMixins(
            "angelica.MixinClonedSectionBiomes",
            "angelica.MixinWorldSliceBiomes",
            "angelica.MixinSmoothBiomeColors",
            "angelica.MixinMCPatcherBiomeColors",
            "angelica.MixinRuShaderMaterials",
            "angelica.MixinAquaticRenderPass")),
    ANGELICA_GLOW_BERRIES(new MixinBuilder("Held glow berries light up with Angelica").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ANGELICA)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .addClientMixins("angelica.MixinGlowBerriesLight")),
    DYNAMIC_SURROUNDINGS(new MixinBuilder("Dynamic Surroundings' weather by tall world climate").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.DYNAMIC_SURROUNDINGS)
        .addClientMixins("dsurround.MixinWeatherUtilsTallClimate"));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }

    /** The late mixins, less those whose mod is a build they were not written against. */
    public static List<String> getLateMixinsForLoader(Set<String> loadedMods) {
        List<String> selected = IMixins.getLateMixins(Mixins.class, loadedMods);
        // The generator, queue and skylight hooks target the GTNH fork's internal data format.
        if (loadedMods.contains("distanthorizons")) {
            var mod = cpw.mods.fml.common.Loader.instance()
                .getIndexedModList()
                .get("distanthorizons");
            if (mod == null || !"3.4.1.1-GTNH".equals(mod.getVersion()))
                selected.removeIf(name -> name.startsWith("distanthorizons."));
        }
        if (loadedMods.contains("BiomesOPlenty")) {
            var mod = cpw.mods.fml.common.Loader.instance()
                .getIndexedModList()
                .get("BiomesOPlenty");
            if (mod == null || !"2.1.0".equals(mod.getVersion()))
                selected.removeIf(name -> name.startsWith("biomesoplenty."));
        }
        if (loadedMods.contains("plantmegapack")) {
            var mods = cpw.mods.fml.common.Loader.instance()
                .getIndexedModList();
            var pmp = mods.get("plantmegapack");
            var fix = mods.get("plantmegapackfix");
            if (pmp == null || fix == null || !"4.33".equals(pmp.getVersion()) || !"1333d4e".equals(fix.getVersion()))
                selected.removeIf(name -> name.startsWith("plantmegapack."));
        }
        if (loadedMods.contains("saltymod")) {
            cpw.mods.fml.common.ModContainer mod = cpw.mods.fml.common.Loader.instance()
                .getIndexedModList()
                .get("saltymod");
            // The reed renderer and render passes as of 2.1.2 and 2.1.3 (2.1.2 added the reed variants).
            String version = mod == null ? null : mod.getVersion();
            if (!industries.angelic.biomic.compat.biome.SaltyBuilds.V2_1_2.equals(version)
                && !industries.angelic.biomic.compat.biome.SaltyBuilds.V2_1_3.equals(version))
                selected.removeIf(name -> name.startsWith("saltymod."));
        }
        String naturaVersion = null;
        if (loadedMods.contains("Natura") || loadedMods.contains("natura")) {
            var mod = cpw.mods.fml.common.Loader.instance()
                .getIndexedModList()
                .get(loadedMods.contains("Natura") ? "Natura" : "natura");
            if (mod != null) naturaVersion = mod.getVersion();
        }
        industries.angelic.biomic.compat.flora.NaturaMixinVersions.filter(selected, loadedMods, naturaVersion);
        return selected;
    }
}
