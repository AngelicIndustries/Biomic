package industries.angelic.biomic.mixins.early.minecraft;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.biomic.client.render.AquaticWaterAccess;

/** Adjacent vanilla water must sample the same source levels as the plants' own water pass. */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocksAquaticWater {

    @WrapOperation(
        method = "getLiquidHeight",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/IBlockAccess;getBlockMetadata(III)I"),
        require = 1)
    private int biomic$cornerLevel(IBlockAccess world, int x, int y, int z, Operation<Integer> original) {
        return AquaticWaterAccess.fluidLevel(world, x, y, z, original.call(world, x, y, z));
    }

    @ModifyArg(
        method = "renderBlockLiquid",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockLiquid;getFlowDirection(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraft/block/material/Material;)D"),
        index = 0,
        require = 1)
    private IBlockAccess biomic$flowDirection(IBlockAccess world, int x, int y, int z, Material material) {
        return AquaticWaterAccess.forFlow(world, material);
    }
}
