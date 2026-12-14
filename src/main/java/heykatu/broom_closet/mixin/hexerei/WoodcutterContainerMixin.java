package heykatu.broom_closet.mixin.hexerei;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

// woodcutter keeps a stale index when the list shrinks, and the output slot checks size >= index. crash.
// targeted by name, no compile dep on Hexerei
@Mixin(targets = "net.joefoxe.hexerei.container.WoodcutterContainer")
public abstract class WoodcutterContainerMixin {
    @Shadow @Final private DataSlot selectedRecipeIndex;
    @Shadow private List<?> recipes;

    @Inject(method = "setupRecipeList(Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void broom_closet$dropStaleSelection(Container container, ItemStack stack, CallbackInfo ci) {
        if (selectedRecipeIndex.get() >= recipes.size()) selectedRecipeIndex.set(-1);
    }
}
