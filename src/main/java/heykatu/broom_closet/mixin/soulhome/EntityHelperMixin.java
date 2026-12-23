package heykatu.broom_closet.mixin.soulhome;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Comparator;
import java.util.List;

// SoulHome's filter breaks after the first reject, so finish the job
// player goes last, FlipDimension measures offsets from them and they move mid-loop
@Mixin(targets = "leaf.soulhome.utils.EntityHelper")
public abstract class EntityHelperMixin {
    @ModifyReturnValue(method = "getEntitiesInRange", at = @At("RETURN"))
    private static List<Entity> broom_closet$filterAll(List<Entity> found, @Local(argsOnly = true) Entity center) {
        return found.stream()
                .filter(e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && !(e instanceof Enemy))
                .sorted(Comparator.comparing(e -> e == center))
                .toList();
    }
}
