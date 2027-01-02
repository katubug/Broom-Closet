package heykatu.broom_closet.tarotcards;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

// asks TarotCards itself, no compile dep
public final class MagicianCard {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final MethodHandle CHECK = find();

    private MagicianCard() {}

    private static MethodHandle find() {
        try {
            Class<?> card = Class.forName("io.github.suel_ki.tarotcards.common.item.tarot.TheMagicianTarot");
            return MethodHandles.publicLookup().findStatic(card, "handleItemDamage",
                    MethodType.methodType(boolean.class, ItemStack.class, LivingEntity.class));
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.warn("Couldn't find The Magician's check, cutting boards will still wear out gold tools", e);
            return null;
        }
    }

    public static boolean protects(ItemStack stack, LivingEntity entity) {
        if (CHECK == null || !stack.isDamageableItem()) return false;
        try {
            return (boolean) CHECK.invokeExact(stack.copy(), entity);
        } catch (Throwable t) {
            return false;
        }
    }
}
