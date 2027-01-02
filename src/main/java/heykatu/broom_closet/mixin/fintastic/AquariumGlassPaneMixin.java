package heykatu.broom_closet.mixin.fintastic;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

// no water texture right behind or in front of a pane, like the full blocks
@Mixin(targets = "net.voidarkana.fintastic.common.block.custom.AquariumGlassPane")
public abstract class AquariumGlassPaneMixin extends Block {
    private AquariumGlassPaneMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean shouldHideAdjacentFluidFace(BlockState state, Direction selfFace, FluidState adjacentFluid) {
        return selfFace.getAxis() == state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis()
                || super.shouldHideAdjacentFluidFace(state, selfFace, adjacentFluid);
    }
}
