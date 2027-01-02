package heykatu.broom_closet.mixin.fintastic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// waterlogged panes draw their own water in front of the glass
// require 0 so a sodium update can't crash the game
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache", remap = false)
public abstract class SodiumFluidMixin {
    @Inject(method = "shouldDrawFullBlockFluidSide", at = @At("HEAD"), cancellable = true, require = 0)
    private void broom_closet$hidePaneWater(BlockState self, BlockGetter view, BlockPos pos, Direction facing, FluidState fluid, VoxelShape shape, CallbackInfoReturnable<Boolean> cir) {
        if (!self.hasProperty(BlockStateProperties.HORIZONTAL_FACING) || self.getValue(BlockStateProperties.HORIZONTAL_FACING) != facing) return;
        var id = BuiltInRegistries.BLOCK.getKey(self.getBlock());
        if (id.getNamespace().equals("fintastic") && id.getPath().contains("aquarium_glass_pane")) cir.setReturnValue(false);
    }
}
