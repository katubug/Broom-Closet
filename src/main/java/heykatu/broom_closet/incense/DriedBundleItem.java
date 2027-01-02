package heykatu.broom_closet.incense;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

// loses 1 durability a second on the plate, same as sage
public class DriedBundleItem extends Item {
    public DriedBundleItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return HexereiSettings.burnSeconds();
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int left = stack.getMaxDamage() - stack.getDamageValue();
        tooltip.add(Component.translatable("item.broom_closet.dried_witchweed_bundle.tooltip.use").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.broom_closet.dried_witchweed_bundle.tooltip.effect", WitchweedFlight.radius()).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("item.broom_closet.dried_witchweed_bundle.tooltip.time", left / 60, left % 60).withStyle(ChatFormatting.GRAY));
    }
}
