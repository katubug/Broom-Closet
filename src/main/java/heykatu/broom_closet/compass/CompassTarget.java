package heykatu.broom_closet.compass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

// structure is only set in Selective mode, so Random never leaks it to the client
public record CompassTarget(GlobalPos pos, Optional<ResourceLocation> structure) {
    public static final Codec<CompassTarget> CODEC = RecordCodecBuilder.create(i -> i.group(
            GlobalPos.CODEC.fieldOf("pos").forGetter(CompassTarget::pos),
            ResourceLocation.CODEC.optionalFieldOf("structure").forGetter(CompassTarget::structure)
    ).apply(i, CompassTarget::new));

    public static final StreamCodec<ByteBuf, CompassTarget> STREAM_CODEC = StreamCodec.composite(
            GlobalPos.STREAM_CODEC, CompassTarget::pos,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), CompassTarget::structure,
            CompassTarget::new);
}
