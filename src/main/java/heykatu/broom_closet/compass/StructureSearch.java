package heykatu.broom_closet.compass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Lists every chunk a structure could start in (just maths, no chunk loading), then checks
// them closest first like /locate does
public final class StructureSearch {
    public record Result(BlockPos pos, ChunkPos chunk, ResourceLocation structure) {
        public SeenStructure asSeen() {
            return new SeenStructure(chunk.toLong(), structure);
        }
    }

    private record Candidate(ChunkPos chunk, StructureSet set, long distSq) {}

    private static final int MAX_CACHE_ENTRIES = 50_000;
    // server thread only
    private static final Map<ResourceKey<Level>, Map<SeenStructure, Boolean>> CACHE = new HashMap<>();

    private StructureSearch() {}

    // radius is in blocks. null if nothing in range
    @Nullable
    public static Result findNearest(ServerLevel level, BlockPos origin, int radius, Set<SeenStructure> exclude) {
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        StructureManager structures = level.structureManager();

        List<Candidate> candidates = new ArrayList<>();
        for (Holder<StructureSet> holder : state.possibleStructureSets()) {
            StructureSet set = holder.value();
            if (set.structures().stream().allMatch(e -> e.structure().is(Compass.IGNORED))) {
                continue;
            }
            collectCandidates(state, set, origin, radius, candidates);
        }
        candidates.sort(Comparator.comparingLong(Candidate::distSq));

        for (Candidate candidate : candidates) {
            Result result = structureAt(level, structures, candidate, exclude);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private static void collectCandidates(ChunkGeneratorStructureState state, StructureSet set, BlockPos origin,
                                          int radius, List<Candidate> out) {
        StructurePlacement placement = set.placement();
        int originX = SectionPos.blockToSectionCoord(origin.getX());
        int originZ = SectionPos.blockToSectionCoord(origin.getZ());
        // +1 in case the locate pos is offset into range
        int chunkRadius = SectionPos.blockToSectionCoord(radius) + 1;

        if (placement instanceof ConcentricRingsStructurePlacement rings) {
            List<ChunkPos> positions = state.getRingPositionsFor(rings);
            if (positions != null) {
                for (ChunkPos chunk : positions) {
                    addIfInRange(placement, chunk, origin, radius, set, out);
                }
            }
        } else if (placement instanceof RandomSpreadStructurePlacement spread) {
            // one possible chunk per cell
            int spacing = spread.spacing();
            int minCellX = Math.floorDiv(originX - chunkRadius, spacing);
            int maxCellX = Math.floorDiv(originX + chunkRadius, spacing);
            int minCellZ = Math.floorDiv(originZ - chunkRadius, spacing);
            int maxCellZ = Math.floorDiv(originZ + chunkRadius, spacing);
            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                    ChunkPos chunk = spread.getPotentialStructureChunk(
                            state.getLevelSeed(), cellX * spacing, cellZ * spacing);
                    if (placement.isStructureChunk(state, chunk.x, chunk.z)) {
                        addIfInRange(placement, chunk, origin, radius, set, out);
                    }
                }
            }
        } else {
            // modded placement type, gotta ask about every chunk
            for (int x = originX - chunkRadius; x <= originX + chunkRadius; x++) {
                for (int z = originZ - chunkRadius; z <= originZ + chunkRadius; z++) {
                    if (placement.isStructureChunk(state, x, z)) {
                        addIfInRange(placement, new ChunkPos(x, z), origin, radius, set, out);
                    }
                }
            }
        }
    }

    private static void addIfInRange(StructurePlacement placement, ChunkPos chunk, BlockPos origin, int radius,
                                     StructureSet set, List<Candidate> out) {
        long distSq = horizontalDistSq(placement.getLocatePos(chunk), origin);
        if (distSq <= (long) radius * radius) {
            out.add(new Candidate(chunk, set, distSq));
        }
    }

    // same check as /locate
    @Nullable
    private static Result structureAt(ServerLevel level, StructureManager structures, Candidate candidate,
                                      Set<SeenStructure> exclude) {
        StructurePlacement placement = candidate.set().placement();
        ChunkPos chunkPos = candidate.chunk();

        for (StructureSet.StructureSelectionEntry entry : candidate.set().structures()) {
            Holder<Structure> holder = entry.structure();
            ResourceLocation id = holder.unwrapKey().map(key -> key.location()).orElse(null);
            if (id == null || holder.is(Compass.IGNORED)
                    || exclude.contains(new SeenStructure(chunkPos.toLong(), id))) {
                continue;
            }

            if (isPresent(level, structures, chunkPos, holder.value(), placement, id)) {
                return new Result(placement.getLocatePos(chunkPos), chunkPos, id);
            }
        }
        return null;
    }

    // never changes for a given world, so cache it
    private static boolean isPresent(ServerLevel level, StructureManager structures, ChunkPos chunkPos,
                                     Structure structure, StructurePlacement placement, ResourceLocation id) {
        Map<SeenStructure, Boolean> cache = CACHE.computeIfAbsent(level.dimension(), key -> new HashMap<>());
        SeenStructure key = new SeenStructure(chunkPos.toLong(), id);
        Boolean cached = cache.get(key);
        if (cached != null) {
            return cached;
        }

        boolean present;
        StructureCheckResult check = structures.checkStructurePresence(chunkPos, structure, placement, false);
        if (check == StructureCheckResult.START_NOT_PRESENT) {
            present = false;
        } else if (check == StructureCheckResult.START_PRESENT) {
            present = true;
        } else {
            // doesn't generate terrain
            ChunkAccess chunk = level.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.STRUCTURE_STARTS);
            StructureStart start = structures.getStartForStructure(SectionPos.bottomOf(chunk), structure, chunk);
            present = start != null && start.isValid();
        }

        if (cache.size() >= MAX_CACHE_ENTRIES) {
            cache.clear();
        }
        cache.put(key, present);
        return present;
    }

    // so results don't leak into the next world
    public static void clearCache() {
        CACHE.clear();
    }

    public static long horizontalDistSq(BlockPos a, BlockPos b) {
        long dx = a.getX() - b.getX();
        long dz = a.getZ() - b.getZ();
        return dx * dx + dz * dz;
    }
}
