package heykatu.broom_closet.compass;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum CompassMode implements StringRepresentable {
    // nearest structure, doesn't say what it is
    RANDOM("random"),
    // names it, cycles outward on each use
    SELECTIVE("selective");

    public static final Codec<CompassMode> CODEC = StringRepresentable.fromEnum(CompassMode::values);
    public static final StreamCodec<ByteBuf, CompassMode> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(b -> b ? SELECTIVE : RANDOM, m -> m == SELECTIVE);

    private final String name;

    CompassMode(String name) {
        this.name = name;
    }

    public CompassMode next() {
        return this == RANDOM ? SELECTIVE : RANDOM;
    }

    public String translationKey() {
        return "item.broom_closet.wayfarers_compass.mode." + name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
