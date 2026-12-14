package heykatu.broom_closet.soulhome.island;

import com.mojang.logging.LogUtils;
import heykatu.broom_closet.soulhome.SoulHomeCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Optional;
import java.util.UUID;

// Re-Create World copies the soul dims in level.dat but not their islands (or our picks),
// so SoulHome loads them as empty void and never builds one. This builds it into the existing level.
public final class SoulIslandRebuild {
    private static final Logger LOGGER = LogUtils.getLogger();

    private SoulIslandRebuild() {}

    public static ResourceKey<Level> key(UUID owner) {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(SoulHomeCompat.MODID, owner.toString()));
    }

    @Nullable
    public static ServerLevel level(MinecraftServer server, UUID owner) {
        return server.getLevel(key(owner));
    }

    // nothing at all around the middle = no island ever got placed
    public static boolean isHollow(ServerLevel level) {
        for (int x = -16; x <= 16; x += 4) {
            for (int z = -16; z <= 16; z += 4) {
                if (level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) > level.getMinBuildHeight()) return false;
            }
        }
        return true;
    }

    // same spot and settings SoulHome uses, see DimensionRegistryMixin
    public static void place(MinecraftServer server, UUID owner, ServerLevel level) {
        SoulIslandChoices choices = SoulIslandChoices.get(server);
        ResourceLocation picked = choices.get(owner);
        if (picked == null) return;
        Optional<StructureTemplate> found = level.getStructureManager().get(picked);
        if (found.isEmpty()) {
            LOGGER.warn("Couldn't rebuild soul island for {}, missing structure {}", owner, picked);
            return;
        }

        StructureTemplate template = found.get();
        StructurePlaceSettings settings = new StructurePlaceSettings().setIgnoreEntities(true).setMirror(Mirror.NONE).setRotation(Rotation.NONE);
        BlockPos pos = new BlockPos(-template.getSize().getX() / 2, 70 - template.getSize().getY(), -template.getSize().getZ() / 2);
        template.placeInWorld(level, pos, BlockPos.ZERO, settings, level.random, Block.UPDATE_CLIENTS);

        BlockPos local = choices.localSpawn(owner);
        if (local != null) choices.setSpawn(owner, StructureTemplate.calculateRelativePosition(settings, local).offset(pos));
        LOGGER.info("Rebuilt empty soul home for {} with {}", owner, picked);
    }
}
