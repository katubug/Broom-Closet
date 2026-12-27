package heykatu.broom_closet.compass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

// start chunk + id
public record SeenStructure(long chunk, ResourceLocation structure) {
    public static final Codec<SeenStructure> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("chunk").forGetter(SeenStructure::chunk),
            ResourceLocation.CODEC.fieldOf("structure").forGetter(SeenStructure::structure)
    ).apply(i, SeenStructure::new));

    public static final StreamCodec<ByteBuf, SeenStructure> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, SeenStructure::chunk,
            ResourceLocation.STREAM_CODEC, SeenStructure::structure,
            SeenStructure::new);
}
