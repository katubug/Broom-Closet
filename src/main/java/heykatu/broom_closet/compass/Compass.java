package heykatu.broom_closet.compass;

import heykatu.broom_closet.BroomCloset;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

// Merged in from the standalone Wayfarer's Compass mod
public class Compass {

    // structures the compass never finds
    public static final TagKey<Structure> IGNORED = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(BroomCloset.MODID, "wayfarers_compass_ignored"));

    public static void register(IEventBus modEventBus) {
        CompassItems.register(modEventBus);
        modEventBus.addListener(Compass::addToCreativeTab);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> StructureSearch.clearCache());
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(CompassItems.WAYFARERS_COMPASS.get());
        }
    }
}
