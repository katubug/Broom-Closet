package heykatu.broom_closet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
@EventBusSubscriber(modid = BroomCloset.MODID)
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // --- SoulHome addon fixes ------------------------------------------------------------------
    // Both are no-ops in a pack without SoulHome installed; see soulhome/SoulHomeCompat.java.
    private static final ModConfigSpec.BooleanValue SOULHOME_WEATHER = BUILDER.comment(
            "Whether weather (heehee) applies inside the soul home dimensions.",
            "Requires SoulHome to be installed. Takes effect on the next /reload."
    ).define("soulhomeWeather", true);

    private static final ModConfigSpec.BooleanValue SOULHOME_SLEEP = BUILDER.comment(
            "Whether sleeping in a soul home passes the night. SoulHome's dimensions delegate their",
            "When on, sleepers in the overworld and in soul homes are counted together against the,",
            "playersSleepingPercentage gamerule, and the overworld's clock is advanced instead.",
            "Requires SoulHome to be installed."
    ).define("soulhomeSleep", true);

    private static final ModConfigSpec.BooleanValue SOULHOME_RESET_PHANTOM_TIMER = BUILDER.comment(
            "When a soul home sleeper passes the night, reset the phantom timer for everyone, not just",
            "the sleeper. Cottage Witch needs this config in order to to mirror Midnight Thoughts'",
            "'resetPhantomTimerForNonSleepers' option, which will otherwise not work when someone",
            "in the Soul Home dimension is sleeping.",
            "Doesn't require SoulHome or Midnight Thoughts.s"
    ).define("soulhomeResetPhantomTimer", true);

    private static final ModConfigSpec.BooleanValue SOULHOME_ISLAND_PICKER = BUILDER.comment(
            "Whether a player's first soul key use opens the island picker instead of SoulHome's random island.",
            "Requires SoulHome."
    ).define("soulhomeIslandPicker", true);

    private static final ModConfigSpec.BooleanValue SOULHOME_FLIGHT = BUILDER.comment(
            "Whether everyone can fly like in creative mode while they're in a soul home.",
            "Requires SoulHome. Takes effect the next time you enter one."
    ).define("soulhomeFlight", true);

    // --- Wayfarer's Compass --------------------------------------------------------------------
    private static final ModConfigSpec.IntValue COMPASS_SEARCH_RADIUS = BUILDER.comment(
            "How far (in blocks) the Wayfarer's Compass looks for structures around the player.",
            "Larger values are slower."
    ).defineInRange("compassSearchRadius", 1024, 64, 8192);

    private static final ModConfigSpec.IntValue COMPASS_COOLDOWN_TICKS = BUILDER.comment(
            "Cooldown (in ticks) between uses of the Wayfarer's Compass."
    ).defineInRange("compassCooldownTicks", 20, 0, 1200);

    private static final ModConfigSpec.BooleanValue COMPASS_SHOW_DISTANCE = BUILDER.comment(
            "Whether the Wayfarer's Compass shows the distance to the structure in Selective mode."
    ).define("compassShowDistance", true);

    static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean soulhomeWeather;
    public static boolean soulhomeSleep;
    public static boolean soulhomeResetPhantomTimer;
    public static boolean soulhomeIslandPicker;
    public static boolean soulhomeFlight;
    public static int compassSearchRadius;
    public static int compassCooldownTicks;
    public static boolean compassShowDistance;

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        // The mod now registers two ModConfigSpecs, and both
        // classes' onLoad listen for any ModConfigEvent. Need this guard
        // so that each only reads values once that spec is done loading.
        if (event.getConfig().getSpec() != SPEC) return;

        soulhomeWeather = SOULHOME_WEATHER.get();
        soulhomeSleep = SOULHOME_SLEEP.get();
        soulhomeResetPhantomTimer = SOULHOME_RESET_PHANTOM_TIMER.get();
        soulhomeIslandPicker = SOULHOME_ISLAND_PICKER.get();
        soulhomeFlight = SOULHOME_FLIGHT.get();
        compassSearchRadius = COMPASS_SEARCH_RADIUS.get();
        compassCooldownTicks = COMPASS_COOLDOWN_TICKS.get();
        compassShowDistance = COMPASS_SHOW_DISTANCE.get();
    }
}
