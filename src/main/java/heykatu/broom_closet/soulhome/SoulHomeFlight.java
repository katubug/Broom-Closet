package heykatu.broom_closet.soulhome;

import heykatu.broom_closet.BroomCloset;
import heykatu.broom_closet.Config;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

// Creative flight for everyone in a soul home, visitors too
@EventBusSubscriber(modid = BroomCloset.MODID)
public final class SoulHomeFlight {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(BroomCloset.MODID, "soulhome_flight");
    private static final AttributeModifier FLIGHT = new AttributeModifier(ID, 1, AttributeModifier.Operation.ADD_VALUE);

    private SoulHomeFlight() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        update(event);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        update(event);
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        update(event);
    }

    private static void update(PlayerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;

        if (Config.soulhomeFlight && SoulHomeCompat.isLoaded() && SoulHomeCompat.isSoulHome(player.level())) {
            flight.addOrUpdateTransientModifier(FLIGHT); // transient, so it never gets saved
        } else {
            flight.removeModifier(ID); // neoforge drops you out of flight by itself
        }
    }
}
