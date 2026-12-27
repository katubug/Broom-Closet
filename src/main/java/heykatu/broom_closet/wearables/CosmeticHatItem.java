package heykatu.broom_closet.wearables;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

// client model hookup lives in WearablesClient
public class CosmeticHatItem extends ArmorItem {

    public CosmeticHatItem(net.minecraft.core.Holder<ArmorMaterial> material, Item.Properties properties) {
        super(material, ArmorItem.Type.HELMET, properties);
    }

    // block models, so the armor buffer needs the block atlas (shaders break otherwise)
    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
