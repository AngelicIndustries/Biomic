package industries.angelic.biomic.mixins.late.distanthorizons;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.core.file.fullDatafile.GeneratedFullDataSourceProvider;

import industries.angelic.biomic.compat.distanthorizons.BiomicLod;

@Mixin(value = GeneratedFullDataSourceProvider.class, remap = false)
public abstract class MixinGeneratedFullDataSourceProvider {

    // DH's CHUNKS_ONLY plan would otherwise keep requesting FEATURES for every completed preview.
    @Inject(method = "getRequiredWorldGenStep", at = @At("HEAD"), cancellable = true, require = 1)
    private void biomic$surface(long pos, CallbackInfoReturnable<EDhApiWorldGenerationStep> result) {
        if (BiomicLod.provider(((AccessorFullDataSourceProvider) this).biomic$levelWrapper()) != null)
            result.setReturnValue(EDhApiWorldGenerationStep.SURFACE);
    }
}
