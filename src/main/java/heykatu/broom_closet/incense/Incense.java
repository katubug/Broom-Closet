package heykatu.broom_closet.incense;

import heykatu.broom_closet.BroomCloset;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// More bundles for Hexerei's sage burning plate. Only registered with Hexerei installed
public final class Incense {
    private static final DeferredRegister<Item> REGISTER = DeferredRegister.create(Registries.ITEM, BroomCloset.MODID);

    public static final DeferredHolder<Item, Item> WITCHWEED_BUNDLE =
            REGISTER.register("witchweed_bundle", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, DriedBundleItem> DRIED_WITCHWEED_BUNDLE =
            REGISTER.register("dried_witchweed_bundle", () -> new DriedBundleItem(new Item.Properties().durability(3600)));

    private Incense() {}

    public static void register(IEventBus modEventBus) {
        REGISTER.register(modEventBus);
        modEventBus.addListener(Incense::addToCreativeTab);
    }

    public static boolean isWitchweed(ItemStack stack) {
        return stack.is(DRIED_WITCHWEED_BUNDLE);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(WITCHWEED_BUNDLE.get());
            event.accept(DRIED_WITCHWEED_BUNDLE.get());
        }
    }
}
