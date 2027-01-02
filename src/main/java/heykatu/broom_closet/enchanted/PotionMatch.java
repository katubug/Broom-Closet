package heykatu.broom_closet.enchanted;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

// brewed potions carry custom effects, a color and a name, so an exact match never works
public final class PotionMatch {
    private PotionMatch() {}

    // is the recipe asking for a potion with an effect? water etc stays exact
    public static boolean wantsEffects(ItemStack needed) {
        return needed.is(Items.POTION) && effects(needed).hasEffects();
    }

    // same effects at the same level or higher. duration and extra effects don't matter
    public static boolean covers(ItemStack needed, ItemStack given) {
        if (!given.is(Items.POTION)) return false;
        for (MobEffectInstance want : effects(needed).getAllEffects()) {
            boolean found = false;
            for (MobEffectInstance have : effects(given).getAllEffects()) {
                if (have.is(want.getEffect()) && have.getAmplifier() >= want.getAmplifier()) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    private static PotionContents effects(ItemStack stack) {
        return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }
}
