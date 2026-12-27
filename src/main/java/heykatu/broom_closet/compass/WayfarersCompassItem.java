package heykatu.broom_closet.compass;

import heykatu.broom_closet.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class WayfarersCompassItem extends Item {
    private static final String KEY = "item.broom_closet.wayfarers_compass.";

    public WayfarersCompassItem(Properties properties) {
        super(properties);
    }

    public static CompassMode getMode(ItemStack stack) {
        return stack.getOrDefault(CompassItems.MODE, CompassMode.RANDOM);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.success(stack);
        }

        if (player.isSecondaryUseActive()) {
            switchMode(stack, player);
        } else {
            if (getMode(stack) == CompassMode.SELECTIVE) {
                searchSelective(serverLevel, player, stack);
            } else {
                searchRandom(serverLevel, player, stack);
            }
            int cooldown = Config.compassCooldownTicks;
            if (cooldown > 0) {
                player.getCooldowns().addCooldown(this, cooldown);
            }
        }
        return InteractionResultHolder.consume(stack);
    }

    private static void switchMode(ItemStack stack, Player player) {
        CompassMode mode = getMode(stack).next();
        stack.set(CompassItems.MODE, mode);
        stack.remove(CompassItems.TARGET);
        stack.remove(CompassItems.SEEN);
        player.displayClientMessage(Component.translatable(KEY + "mode_switched",
                Component.translatable(mode.translationKey()).withStyle(ChatFormatting.AQUA)), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.PLAYERS, 0.4F, 1.4F);
    }

    // always the closest one, never says what it is
    private static void searchRandom(ServerLevel level, Player player, ItemStack stack) {
        StructureSearch.Result result = StructureSearch.findNearest(
                level, player.blockPosition(), Config.compassSearchRadius, Set.of());
        stack.remove(CompassItems.SEEN);
        if (result == null) {
            stack.remove(CompassItems.TARGET);
            fail(player, Component.translatable(KEY + "nothing_found", Config.compassSearchRadius));
            return;
        }
        stack.set(CompassItems.TARGET,
                new CompassTarget(GlobalPos.of(level.dimension(), result.pos()), Optional.empty()));
        succeed(player, Component.translatable(KEY + "found_random"));
    }

    // closest one not shown yet, starts over when it runs out
    private static void searchSelective(ServerLevel level, Player player, ItemStack stack) {
        List<SeenStructure> seen = new ArrayList<>(stack.getOrDefault(CompassItems.SEEN, List.of()));
        CompassTarget previous = stack.get(CompassItems.TARGET);
        if (previous != null && !previous.pos().dimension().equals(level.dimension())) {
            seen.clear();
        }

        BlockPos origin = player.blockPosition();
        int radius = Config.compassSearchRadius;
        StructureSearch.Result result = StructureSearch.findNearest(level, origin, radius, new HashSet<>(seen));

        if (result == null) {
            stack.remove(CompassItems.TARGET);
            stack.remove(CompassItems.SEEN);
            fail(player, Component.translatable(KEY + (seen.isEmpty() ? "nothing_found" : "no_more"), radius));
            return;
        }

        seen.add(result.asSeen());
        stack.set(CompassItems.SEEN, List.copyOf(seen));
        stack.set(CompassItems.TARGET,
                new CompassTarget(GlobalPos.of(level.dimension(), result.pos()), Optional.of(result.structure())));

        MutableComponent name = structureName(result.structure()).withStyle(ChatFormatting.GOLD);
        Component message;
        if (Config.compassShowDistance) {
            int distance = (int) Math.round(Math.sqrt(StructureSearch.horizontalDistSq(result.pos(), origin)));
            message = Component.translatable(KEY + "found_selective_distance", name, distance, seen.size());
        } else {
            message = Component.translatable(KEY + "found_selective", name, seen.size());
        }
        succeed(player, message);
    }

    private static void succeed(Player player, Component message) {
        player.displayClientMessage(message, true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK,
                SoundSource.PLAYERS, 0.6F, 1.2F);
    }

    private static void fail(Player player, MutableComponent message) {
        player.displayClientMessage(message.withStyle(ChatFormatting.RED), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH,
                SoundSource.PLAYERS, 0.3F, 1.6F);
    }

    // structure.<namespace>.<path> lang key, or a prettied-up id
    public static MutableComponent structureName(ResourceLocation id) {
        String path = id.getPath();
        String leaf = path.substring(path.lastIndexOf('/') + 1);
        StringBuilder fallback = new StringBuilder();
        for (String word : leaf.split("_")) {
            if (word.isEmpty()) {
                continue;
            }
            if (!fallback.isEmpty()) {
                fallback.append(' ');
            }
            fallback.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return Component.translatableWithFallback(Util.makeDescriptionId("structure", id), fallback.toString());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompassMode mode = getMode(stack);
        tooltip.add(Component.translatable(KEY + "tooltip.mode",
                Component.translatable(mode.translationKey()).withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY));

        CompassTarget target = stack.get(CompassItems.TARGET);
        if (target != null && target.structure().isPresent()) {
            tooltip.add(Component.translatable(KEY + "tooltip.target",
                    structureName(target.structure().get()).withStyle(ChatFormatting.GOLD))
                    .withStyle(ChatFormatting.GRAY));
        } else if (target != null) {
            tooltip.add(Component.translatable(KEY + "tooltip.target_unknown").withStyle(ChatFormatting.GRAY));
        }

        tooltip.add(Component.translatable(KEY + "tooltip.use." + mode.getSerializedName())
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable(KEY + "tooltip.sneak_use").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
