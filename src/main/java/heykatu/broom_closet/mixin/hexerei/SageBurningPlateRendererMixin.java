package heykatu.broom_closet.mixin.hexerei;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import heykatu.broom_closet.incense.Incense;
import heykatu.broom_closet.incense.client.IncenseClient;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.joefoxe.hexerei.tileentity.renderer.SageBurningPlateRenderer")
public abstract class SageBurningPlateRendererMixin {
    @Unique private boolean broom_closet$witchweed;

    @WrapOperation(method = "render(Lnet/joefoxe/hexerei/tileentity/SageBurningPlateTile;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"))
    private boolean broom_closet$drawWitchweed(ItemStack stack, Item sage, Operation<Boolean> original) {
        broom_closet$witchweed = Incense.isWitchweed(stack);
        return broom_closet$witchweed || original.call(stack, sage);
    }

    @ModifyVariable(method = "renderBakedModel", at = @At("HEAD"), argsOnly = true)
    private ModelResourceLocation broom_closet$pinkModel(ModelResourceLocation model) {
        return broom_closet$witchweed ? IncenseClient.witchweedVersion(model) : model;
    }
}
