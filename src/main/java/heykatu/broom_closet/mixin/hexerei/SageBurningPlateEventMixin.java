package heykatu.broom_closet.mixin.hexerei;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import heykatu.broom_closet.incense.Incense;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// witchweed is for flying, only sage keeps mobs away
@Mixin(targets = "net.joefoxe.hexerei.events.SageBurningPlateEvent")
public abstract class SageBurningPlateEventMixin {
    @WrapOperation(method = "onEntitySpawnCheck", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"))
    private Comparable<?> broom_closet$onlySageBlocksSpawns(BlockState state, Property<?> lit, Operation<Comparable<?>> original,
                                                            @Local ServerLevel level, @Local(ordinal = 1) BlockPos platePos) {
        Comparable<?> value = original.call(state, lit);
        if (Boolean.TRUE.equals(value) && level.getBlockEntity(platePos) instanceof Container plate && Incense.isWitchweed(plate.getItem(0))) {
            return false;
        }
        return value;
    }
}
