package heykatu.broom_closet.compass;

import heykatu.broom_closet.BroomCloset;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class CompassItems {

    private static final DeferredRegister<Item> REGISTER =
            DeferredRegister.create(Registries.ITEM, BroomCloset.MODID);

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, BroomCloset.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompassMode>> MODE =
            COMPONENTS.registerComponentType("compass_mode", b -> b
                    .persistent(CompassMode.CODEC)
                    .networkSynchronized(CompassMode.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompassTarget>> TARGET =
            COMPONENTS.registerComponentType("compass_target", b -> b
                    .persistent(CompassTarget.CODEC)
                    .networkSynchronized(CompassTarget.STREAM_CODEC));

    // already shown this Selective cycle
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<SeenStructure>>> SEEN =
            COMPONENTS.registerComponentType("compass_seen", b -> b
                    .persistent(SeenStructure.CODEC.listOf())
                    .networkSynchronized(SeenStructure.STREAM_CODEC.apply(ByteBufCodecs.list())));

    public static final DeferredHolder<Item, WayfarersCompassItem> WAYFARERS_COMPASS =
            REGISTER.register("wayfarers_compass", () -> new WayfarersCompassItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
        COMPONENTS.register(bus);
    }
}
