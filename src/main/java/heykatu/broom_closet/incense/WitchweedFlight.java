package heykatu.broom_closet.incense;

import heykatu.broom_closet.BroomCloset;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Creative flight near a plate that's burning witchweed
@EventBusSubscriber(modid = BroomCloset.MODID)
public final class WitchweedFlight {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(BroomCloset.MODID, "witchweed_flight");
    private static final AttributeModifier FLIGHT = new AttributeModifier(ID, 1, AttributeModifier.Operation.ADD_VALUE);
    private static final int MIN_RADIUS = 30;

    // game time each player's flight runs out
    private static final Map<UUID, Long> UNTIL = new HashMap<>();

    private WitchweedFlight() {}

    public static int radius() {
        return Math.max(MIN_RADIUS, HexereiSettings.range());
    }

    // called every tick by burning plates
    public static void pulse(ServerLevel level, BlockPos plate) {
        long now = level.getGameTime();
        if (now % 20 != 0) return;
        double radius = radius();
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(plate.getCenter()) > radius * radius) continue;
            AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
            if (flight == null) continue;
            UNTIL.put(player.getUUID(), now + 40);
            flight.addOrUpdateTransientModifier(FLIGHT);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Long until = UNTIL.get(player.getUUID());
        if (until == null || player.level().getGameTime() < until) return;
        UNTIL.remove(player.getUUID());

        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;
        boolean flying = player.getAbilities().flying;
        flight.removeModifier(ID);
        // don't drop people to their death
        if (flying && !player.mayFly()) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UNTIL.remove(event.getEntity().getUUID());
    }
}
