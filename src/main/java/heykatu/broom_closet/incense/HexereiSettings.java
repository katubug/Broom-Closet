package heykatu.broom_closet.incense;

import net.neoforged.neoforge.common.ModConfigSpec;

// Hexerei's own sage settings, no compile dep on it
final class HexereiSettings {
    private static final ModConfigSpec.ConfigValue<?> RANGE = find("SAGE_BURNING_PLATE_RANGE");
    private static final ModConfigSpec.ConfigValue<?> DURATION = find("SAGE_BUNDLE_DURATION");

    private HexereiSettings() {}

    static int range() {
        return read(RANGE, 48);
    }

    static int burnSeconds() {
        return read(DURATION, 3600);
    }

    private static ModConfigSpec.ConfigValue<?> find(String name) {
        try {
            return (ModConfigSpec.ConfigValue<?>) Class.forName("net.joefoxe.hexerei.config.HexConfig").getField(name).get(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static int read(ModConfigSpec.ConfigValue<?> value, int fallback) {
        try {
            return value != null && value.get() instanceof Integer i ? i : fallback;
        } catch (IllegalStateException e) {
            return fallback; // config isn't loaded yet
        }
    }
}
