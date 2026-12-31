package heykatu.broom_closet.fieldguide;

import com.evandev.fieldguide.api.attribute.AttributeProvider;
import com.evandev.fieldguide.api.attribute.AttributeRegistry;
import com.evandev.fieldguide.api.attribute.GuideAttribute;
import heykatu.broom_closet.BroomCloset;
import heykatu.broom_closet.ClientConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// Adds the taming/breeding icons to Field Guide's animal pages. Only load this if Field Guide is installed.
public class FieldGuideAnimalIcons implements AttributeProvider {
    private static final ResourceLocation TAME_ICON = icon("tame");
    private static final ResourceLocation BREED_ICON = icon("breed");

    public static void register() {
        AnimalInfo.dropExample();
        AttributeRegistry.register(new FieldGuideAnimalIcons());
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> {
            // singleplayer fires this on the server thread too
            if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED) AnimalInfo.clearCache();
        });
    }

    @Override
    public List<GuideAttribute> getAttributes(Object entry, @Nullable Entity renderedEntity) {
        List<GuideAttribute> out = new ArrayList<>();
        if (!ClientConfig.fieldGuideAnimalInfo || renderedEntity == null) return out;

        AnimalInfo.Info info = AnimalInfo.get(renderedEntity);
        if (info == null) return out;
        if (info.tame() != null) add(out, TAME_ICON, Component.translatable("fieldguide.broom_closet.taming", info.tame()));
        if (info.breed() != null) add(out, BREED_ICON, Component.translatable("fieldguide.broom_closet.breeding", info.breed()));
        return out;
    }

    private static void add(List<GuideAttribute> out, ResourceLocation icon, Component tooltip) {
        out.add(GuideAttribute.of(icon, 0, 0, 9, 9, 9, 9, null, tooltip));
    }

    private static ResourceLocation icon(String name) {
        return ResourceLocation.fromNamespaceAndPath(BroomCloset.MODID, "textures/gui/fieldguide/" + name + ".png");
    }
}
