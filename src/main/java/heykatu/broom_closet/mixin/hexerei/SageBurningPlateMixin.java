package heykatu.broom_closet.mixin.hexerei;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import heykatu.broom_closet.incense.Incense;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// flint and steel only lights sage
@Mixin(targets = "net.joefoxe.hexerei.block.custom.SageBurningPlate")
public abstract class SageBurningPlateMixin {
    // the first is() looks for the crow flute
    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean broom_closet$lightWitchweed(ItemStack stack, Item sage, Operation<Boolean> original) {
        return original.call(stack, sage) || Incense.isWitchweed(stack);
    }
}
