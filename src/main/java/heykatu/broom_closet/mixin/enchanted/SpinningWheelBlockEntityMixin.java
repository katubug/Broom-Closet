package heykatu.broom_closet.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import heykatu.broom_closet.enchanted.PotionMatch;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// the wheel checks again when it uses up the ingredients
@Mixin(targets = "net.favouriteless.enchanted.common.blocks.entity.SpinningWheelBlockEntity")
public abstract class SpinningWheelBlockEntityMixin {
    @WrapOperation(method = "spin", at = @At(value = "INVOKE", target = "Lnet/favouriteless/enchanted/common/util/ItemUtils;isSameItemPartial(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean broom_closet$matchPotionEffects(ItemStack given, ItemStack needed, Operation<Boolean> original) {
        return PotionMatch.wantsEffects(needed) ? PotionMatch.covers(needed, given) : original.call(given, needed);
    }
}
