package heykatu.broom_closet.mixin.enchanted;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import heykatu.broom_closet.enchanted.PotionMatch;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// same as the kettle one, but the arguments are flipped here
@Mixin(targets = "net.favouriteless.enchanted.common.recipes.SpinningRecipe")
public abstract class SpinningRecipeMixin {
    @WrapOperation(method = "matches(Lnet/favouriteless/enchanted/common/recipes/recipe_inputs/ListInput;Lnet/minecraft/world/level/Level;)Z", at = @At(value = "INVOKE", target = "Lnet/favouriteless/enchanted/common/util/ItemUtils;isSameItemPartial(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean broom_closet$matchPotionEffects(ItemStack given, ItemStack needed, Operation<Boolean> original) {
        return PotionMatch.wantsEffects(needed) ? PotionMatch.covers(needed, given) : original.call(given, needed);
    }
}
