package heykatu.broom_closet.mixin.hexerei;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

// chained recipes (a -> b -> c) kept drying by themselves, then ate whatever went in the slot next
// targeted by name, no compile dep on Hexerei
@Mixin(targets = "net.joefoxe.hexerei.tileentity.DryingRackTile")
public abstract class DryingRackTileMixin {
    @Shadow protected NonNullList<ItemStack> items;
    @Shadow public boolean[] crafted;
    @Shadow public boolean[] crafting;
    @Shadow public ItemStack[] output;

    @Unique private boolean[] broom_closet$craftedBefore;

    // clear leftovers from emptied slots
    @Inject(method = "tick()V", at = @At("HEAD"))
    private void broom_closet$resetStaleSlots(CallbackInfo ci) {
        for (int i = 0; i < crafting.length; i++) {
            if (items.get(i).isEmpty()) {
                crafted[i] = false;
                crafting[i] = false;
            } else if (output[i].isEmpty()) {
                crafting[i] = false;
            }
        }
    }

    // finished items wait to be picked up, so hide them from the recipe lookup
    @Redirect(method = "craft()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/NonNullList;get(I)Ljava/lang/Object;"))
    private Object broom_closet$skipFinished(NonNullList<ItemStack> list, int slot) {
        return crafted[slot] && !crafting[slot] ? ItemStack.EMPTY : list.get(slot);
    }

    // hexerei un-finishes all 3 slots when slot 0 gets pulled from, and never does 1 or 2
    @Inject(method = "removeItem(II)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void broom_closet$rememberFinished(int slot, int amount, CallbackInfoReturnable<ItemStack> cir) {
        broom_closet$craftedBefore = Arrays.copyOf(crafted, crafted.length); // mixin chokes on array clone()
    }

    @Inject(method = "removeItem(II)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void broom_closet$restoreFinished(int slot, int amount, CallbackInfoReturnable<ItemStack> cir) {
        System.arraycopy(broom_closet$craftedBefore, 0, crafted, 0, crafted.length);
        if (items.get(slot).isEmpty()) {
            crafted[slot] = false;
            crafting[slot] = false;
        }
    }
}
