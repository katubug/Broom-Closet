package heykatu.broom_closet.mixin.hexerei;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import heykatu.broom_closet.incense.Incense;
import heykatu.broom_closet.incense.WitchweedFlight;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.joefoxe.hexerei.tileentity.SageBurningPlateTile")
public abstract class SageBurningPlateTileMixin {
    @WrapOperation(method = "canPlaceItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean broom_closet$acceptWitchweed(ItemStack stack, Item sage, Operation<Boolean> original) {
        return original.call(stack, sage) || Incense.isWitchweed(stack);
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void broom_closet$witchweedFlight(CallbackInfo ci) {
        BlockEntity plate = (BlockEntity) (Object) this;
        if (plate.getLevel() instanceof ServerLevel level
                && plate.getBlockState().getValue(BlockStateProperties.LIT)
                && Incense.isWitchweed(((Container) plate).getItem(0))) {
            WitchweedFlight.pulse(level, plate.getBlockPos());
        }
    }
}
