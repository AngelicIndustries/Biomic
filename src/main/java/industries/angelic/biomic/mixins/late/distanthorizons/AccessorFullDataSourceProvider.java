package industries.angelic.biomic.mixins.late.distanthorizons;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataSourceProviderV2;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;

@Mixin(value = FullDataSourceProviderV2.class, remap = false)
public interface AccessorFullDataSourceProvider {

    @Accessor("levelWrapper")
    ILevelWrapper biomic$levelWrapper();
}
