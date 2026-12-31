package heykatu.broom_closet.fieldguide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import heykatu.broom_closet.BroomCloset;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Taming/breeding foods per animal. No Field Guide classes in here, this loads without it.
@EventBusSubscriber(modid = BroomCloset.MODID, value = Dist.CLIENT)
public class AnimalInfo {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(BroomCloset.MODID, "fieldguide_animals.json");
    private static final int MAX_LISTED = 6;

    // null breed = figure it out from isFood
    private record Entry(List<String> tame, @Nullable List<String> breed) {}

    public record Info(@Nullable Component tame, @Nullable Component breed) {}

    private static final Map<ResourceLocation, Entry> ENTRIES = new HashMap<>();
    private static final Map<EntityType<?>, Info> CACHE = new HashMap<>();

    @SubscribeEvent
    static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        if (!ModList.get().isLoaded("fieldguide")) return;
        event.registerReloadListener((ResourceManagerReloadListener) AnimalInfo::load);
    }

    private static void load(ResourceManager manager) {
        ENTRIES.clear();
        clearCache();
        // merges every pack's copy, so kubejs/assets only needs the animals it adds or changes
        for (Resource resource : manager.getResourceStack(FILE)) {
            try (Reader reader = resource.openAsReader()) {
                for (Map.Entry<String, JsonElement> e : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                    JsonObject obj = e.getValue().getAsJsonObject();
                    List<String> tame = strings(obj, "tame");
                    ENTRIES.put(ResourceLocation.parse(e.getKey()), new Entry(tame == null ? List.of() : tame, strings(obj, "breed")));
                }
            } catch (Exception ex) {
                LOGGER.error("Bad {} in {}", FILE, resource.sourcePackId(), ex);
            }
        }
    }

    // just for people to copy from, nothing reads it
    static void dropExample() {
        String name = "fieldguide_animals.example.json";
        Path target = FMLPaths.CONFIGDIR.get().resolve(BroomCloset.MODID).resolve(name);
        if (Files.exists(target)) return;
        try {
            Files.createDirectories(target.getParent());
            Path source = ModList.get().getModFileById(BroomCloset.MODID).getFile().findResource("assets", BroomCloset.MODID, name);
            Files.write(target, Files.readAllBytes(source));
        } catch (IOException ex) {
            LOGGER.warn("Couldn't write {}", target, ex);
        }
    }

    // tags change per world, so do the item lists
    public static void clearCache() {
        CACHE.clear();
    }

    @Nullable
    public static Info get(Entity entity) {
        EntityType<?> type = entity.getType();
        Entry entry = ENTRIES.get(BuiltInRegistries.ENTITY_TYPE.getKey(type));
        if (entry == null) return null;
        return CACHE.computeIfAbsent(type, t -> new Info(
                describe(entity, entry.tame()),
                entry.breed() != null ? describe(entity, entry.breed()) : listItems(foodsOf(entity), List.of())
        ));
    }

    // "#tag", "mod:item", "food" for whatever isFood takes, anything else is plain text/a lang key
    @Nullable
    private static Component describe(Entity entity, List<String> values) {
        Set<Item> items = new LinkedHashSet<>();
        List<Component> text = new ArrayList<>();
        for (String value : values) {
            if (value.equals("food")) {
                items.addAll(foodsOf(entity));
            } else if (value.startsWith("#")) {
                TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(value.substring(1)));
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) items.add(holder.value());
            } else if (value.contains(":") && ResourceLocation.tryParse(value) != null) {
                BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(value)).ifPresent(items::add);
            } else {
                text.add(Component.translatable(value));
            }
        }
        return listItems(items, text);
    }

    private static Set<Item> foodsOf(Entity entity) {
        Set<Item> foods = new LinkedHashSet<>();
        if (!(entity instanceof Animal animal)) return foods;
        try {
            for (Item item : BuiltInRegistries.ITEM) {
                if (animal.isFood(item.getDefaultInstance())) foods.add(item);
            }
        } catch (RuntimeException ex) {
            LOGGER.warn("Couldn't work out breeding foods for {}", entity.getType(), ex);
        }
        return foods;
    }

    @Nullable
    private static Component listItems(Set<Item> items, List<Component> text) {
        // keyed by name, a few mods have their own corn etc
        Map<String, Component> itemNames = new LinkedHashMap<>();
        for (Item item : items) {
            Component name = item.getDefaultInstance().getHoverName();
            itemNames.putIfAbsent(name.getString(), name);
        }
        List<Component> names = new ArrayList<>(text);
        itemNames.values().stream().limit(MAX_LISTED).forEach(names::add);
        if (names.isEmpty()) return null;
        Component list = ComponentUtils.formatList(names, Component.literal(", "));
        int extra = itemNames.size() - MAX_LISTED;
        return extra > 0 ? Component.translatable("fieldguide.broom_closet.and_more", list, extra) : list;
    }

    private static @Nullable List<String> strings(JsonObject obj, String key) {
        if (!obj.has(key)) return null;
        List<String> out = new ArrayList<>();
        JsonArray array = obj.getAsJsonArray(key);
        for (JsonElement e : array) out.add(e.getAsString());
        return out;
    }
}
