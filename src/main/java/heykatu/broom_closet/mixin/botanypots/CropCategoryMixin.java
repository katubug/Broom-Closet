package heykatu.broom_closet.mixin.botanypots;

import heykatu.broom_closet.botanypots.CropPots;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// adds a slot for which pots a crop grows in. has to go last, the category reads slots 0 and 1 by index
// targeted by name, no compile dep on Botany Pots
@Mixin(targets = "net.darkhax.botanypots.common.addons.jei.crop.CropCategory")
public abstract class CropCategoryMixin {
    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lnet/darkhax/botanypots/common/addons/jei/crop/CropInfo;Lmezz/jei/api/recipe/IFocusGroup;)V", at = @At("TAIL"))
    private void broom_closet$addPotSlot(IRecipeLayoutBuilder builder, @Coerce Object crop, IFocusGroup focuses, CallbackInfo ci) {
        CropPots.addSlot(builder, crop);
    }
}
