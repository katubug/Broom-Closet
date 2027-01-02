package heykatu.broom_closet.incense.client;

import heykatu.broom_closet.BroomCloset;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.HashMap;
import java.util.Map;

// Pink versions of the bundle models the plate draws
@EventBusSubscriber(modid = BroomCloset.MODID, value = Dist.CLIENT)
public final class IncenseClient {
    private static final Map<ModelResourceLocation, ModelResourceLocation> SAGE_TO_WITCHWEED = new HashMap<>();

    static {
        for (int stage = 1; stage <= 5; stage++) {
            for (String lit : new String[]{"", "_lit"}) {
                SAGE_TO_WITCHWEED.put(
                        model("hexerei", "block/dried_sage_bundle_plate_" + stage + lit),
                        model(BroomCloset.MODID, "block/dried_witchweed_bundle_plate_" + stage + lit));
            }
        }
    }

    private IncenseClient() {}

    private static ModelResourceLocation model(String namespace, String path) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public static ModelResourceLocation witchweedVersion(ModelResourceLocation sage) {
        return SAGE_TO_WITCHWEED.getOrDefault(sage, sage);
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        if (!ModList.get().isLoaded("hexerei")) return;
        SAGE_TO_WITCHWEED.values().forEach(event::register);
    }
}
