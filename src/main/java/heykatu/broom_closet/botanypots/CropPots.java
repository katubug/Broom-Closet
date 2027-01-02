package heykatu.broom_closet.botanypots;

import com.mojang.logging.LogUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import org.slf4j.Logger;

import java.util.List;
import java.util.Optional;

// works out which pots a crop takes. all reflection, no compile dep on Botany Pots
public final class CropPots {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static List<Block> pots;

    private CropPots() {
    }

    public static void addSlot(IRecipeLayoutBuilder builder, Object cropInfo) {
        try {
            Optional<BlockPredicate> needs = potPredicate(cropInfo);
            List<ItemStack> stacks = pots().stream().filter(pot -> accepts(needs, pot)).map(ItemStack::new).toList();
            if (stacks.isEmpty()) return;
            // render only when any pot works, or looking up a pot would list every crop
            builder.addSlot(needs.isPresent() ? RecipeIngredientRole.CATALYST : RecipeIngredientRole.RENDER_ONLY, 7, 20)
                    .setStandardSlotBackground()
                    .addItemStacks(stacks)
                    .addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.translatable(
                            needs.isPresent() ? "jei.broom_closet.crop_pot.some" : "jei.broom_closet.crop_pot.any")
                            .withStyle(needs.isPresent() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY)));
        } catch (ReflectiveOperationException | ClassCastException e) {
            LOGGER.warn("Couldn't read the pots for a botany pot crop", e);
        }
    }

    // only looks at the blocks part, pots don't have states worth checking here
    private static boolean accepts(Optional<BlockPredicate> needs, Block pot) {
        return needs.flatMap(BlockPredicate::blocks).map(set -> set.contains(pot.builtInRegistryHolder())).orElse(true);
    }

    @SuppressWarnings("unchecked")
    private static Optional<BlockPredicate> potPredicate(Object cropInfo) throws ReflectiveOperationException {
        ResourceLocation id = (ResourceLocation) cropInfo.getClass().getMethod("id").invoke(cropInfo);
        var level = Minecraft.getInstance().level;
        var holder = level == null ? null : level.getRecipeManager().byKey(id).orElse(null);
        if (holder == null) return Optional.empty();
        Object properties = holder.value().getClass().getMethod("getBasicProperties").invoke(holder.value());
        return (Optional<BlockPredicate>) properties.getClass().getMethod("potPredicate").invoke(properties);
    }

    private static List<Block> pots() throws ClassNotFoundException {
        if (pots == null) {
            Class<?> potClass = Class.forName("net.darkhax.botanypots.common.impl.block.BotanyPotBlock");
            pots = BuiltInRegistries.BLOCK.stream().filter(potClass::isInstance).toList();
        }
        return pots;
    }
}
