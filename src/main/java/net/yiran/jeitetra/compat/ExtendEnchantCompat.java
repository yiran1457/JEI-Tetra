package net.yiran.jeitetra.compat;

import net.minecraftforge.fml.ModList;
import net.yiran.jeitetra.gui.detail.DetailFrame;
import net.yiran.jeitetra.util.I18nWrapper;
import net.yiran.tee.TetraExtendEnchant;
import net.yiran.tee.core.IEnchantmentsDataProvider;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.VariantData;

public class ExtendEnchantCompat {
    public static boolean isLoad = ModList.get().isLoaded(TetraExtendEnchant.MODID);

    public static void addVariantData(DetailFrame data, VariantData variantData) {
        if (!isLoad) return;
        addEnchantData(data, (IEnchantmentsDataProvider) variantData);
    }

    public static void addMaterialData(DetailFrame data, MaterialData materialData) {
        if (!isLoad) return;
        addEnchantData(data, (IEnchantmentsDataProvider) materialData);
    }

    private static void addEnchantData(DetailFrame data, IEnchantmentsDataProvider dataProvider) {
        var enchantments = dataProvider.getEnchantmentData().getEnchantmentsMap();
        if (enchantments.isEmpty()) return;
        data.text(5, I18nWrapper.get("tetra.holo.craft.materials.stat.enchantmentsT"));
        enchantments.forEach((enchantment, value) -> {
            String nameKey = enchantment.getDescriptionId();
            data.text(10, I18nWrapper.get(nameKey) + " : " + String.format("%.02f", value))
                    .tooltipIfPresent(nameKey + ".desc");
        });
    }
}
