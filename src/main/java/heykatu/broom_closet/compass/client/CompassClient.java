package heykatu.broom_closet.compass.client;

import heykatu.broom_closet.BroomCloset;
import heykatu.broom_closet.compass.CompassItems;
import heykatu.broom_closet.compass.CompassTarget;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = BroomCloset.MODID, value = Dist.CLIENT)
public final class CompassClient {
    private CompassClient() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // same needle as the vanilla compass, spins with no target
        event.enqueueWork(() -> ItemProperties.register(
                CompassItems.WAYFARERS_COMPASS.get(),
                ResourceLocation.withDefaultNamespace("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> {
                    CompassTarget target = stack.get(CompassItems.TARGET);
                    return target == null ? null : target.pos();
                })));
    }
}
