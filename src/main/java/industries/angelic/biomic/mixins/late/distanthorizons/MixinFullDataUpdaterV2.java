package industries.angelic.biomic.mixins.late.distanthorizons;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataSourceProviderV2;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataUpdaterV2;
import com.seibel.distanthorizons.core.generation.DhLightingEngine;

import industries.angelic.biomic.compat.distanthorizons.BiomicLod;

@Mixin(value = FullDataUpdaterV2.class, remap = false)
public abstract class MixinFullDataUpdaterV2 {

    @Shadow
    @Final
    private FullDataSourceProviderV2 provider;

    // The merged section is locked here. DH clears its skylight before spreading light from open columns.
    @WrapOperation(
        method = "updateDataSource",
        at = @At(
            value = "INVOKE",
            target = "Lcom/seibel/distanthorizons/core/generation/DhLightingEngine;bakeDataSourceSkyLight(Lcom/seibel/distanthorizons/core/dataObjects/fullData/sources/FullDataSourceV2;I)V"),
        require = 1)
    private void biomic$islandLight(DhLightingEngine engine, FullDataSourceV2 section, int sky, Operation<Void> bake) {
        var level = ((AccessorFullDataSourceProvider) provider).biomic$levelWrapper();
        short[] gaps = sky == 15 && BiomicLod.provider(level) != null ? BiomicLod.islandGaps(section) : null;
        bake.call(engine, section, sky);
        if (gaps != null) BiomicLod.restoreIslandLight(section, gaps);
    }
}
