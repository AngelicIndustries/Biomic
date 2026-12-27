package industries.angelic.biomic.mixins.late.distanthorizons;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.objects.data.IDhApiFullDataSource;
import com.seibel.distanthorizons.core.generation.DhWorldGenerator;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IServerLevelWrapper;

import industries.angelic.biomic.compat.distanthorizons.BiomicLod;
import industries.angelic.biomic.world.ChunkProviderBiomicTall;

@Mixin(value = DhWorldGenerator.class, remap = false)
public abstract class MixinDhWorldGenerator {

    @Shadow
    @Final
    public IServerLevelWrapper serverLevelWrapper;

    @Unique
    private BiomicLod biomic$preview;

    @Unique
    private boolean biomic$closed;

    @Inject(method = "generateLod", at = @At("HEAD"), cancellable = true, require = 1)
    private void biomic$generate(int minX, int minZ, int sectionX, int sectionZ, byte detail, IDhApiFullDataSource data,
        EDhApiDistantGeneratorMode mode, ExecutorService executor, Consumer<IDhApiFullDataSource> consumer,
        CallbackInfoReturnable<CompletableFuture<Void>> result) {
        if (detail != 0 || mode == EDhApiDistantGeneratorMode.PRE_EXISTING_ONLY) return;
        ChunkProviderBiomicTall terrain = BiomicLod.provider(serverLevelWrapper);
        if (terrain == null) return;
        BiomicLod preview;
        synchronized (this) {
            if (biomic$closed) {
                CompletableFuture<Void> cancelled = new CompletableFuture<>();
                cancelled.cancel(false);
                result.setReturnValue(cancelled);
                return;
            }
            if (biomic$preview == null) biomic$preview = new BiomicLod(serverLevelWrapper, terrain);
            preview = biomic$preview;
        }
        result.setReturnValue(CompletableFuture.runAsync(() -> {
            preview.generate(minX, minZ, data);
            consumer.accept(data);
        }, executor));
    }

    @Inject(method = "close", at = @At("HEAD"), require = 1)
    private void biomic$close(CallbackInfo ci) {
        synchronized (this) {
            biomic$closed = true;
            if (biomic$preview != null) biomic$preview.close();
        }
    }
}
