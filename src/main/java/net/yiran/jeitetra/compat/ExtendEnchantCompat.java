package net.yiran.jeitetra.compat;

import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.fml.ModList;
import net.yiran.jeitetra.util.GuiCustomData;
import net.yiran.jeitetra.util.GuiMultiInfo;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.VariantData;

import java.util.Map;
import java.util.stream.Collectors;

public class ExtendEnchantCompat {
    public static boolean isLoad = ModList.get().isLoaded("tetra_extend_enchant");

    public static void addVariantData(GuiCustomData data, VariantData variantData) {
        if (!isLoad) return;
        addEnchantData(data, variantData);
    }

    public static void addMaterialData(GuiCustomData data, MaterialData materialData) {
        if (!isLoad) return;
        addEnchantData(data, materialData);
    }

    @SuppressWarnings("unchecked")
    private static void addEnchantData(GuiCustomData data, Object dataProvider) {
        Map<Enchantment, Double> enchantments;
        try {
            var enchantmentData = dataProvider.getClass().getMethod("getEnchantmentData").invoke(dataProvider);
            enchantments = (Map<Enchantment, Double>) enchantmentData.getClass().getMethod("getEnchantmentsMap").invoke(enchantmentData);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        if (enchantments.isEmpty()) return;
        data.addChild(new GuiMultiInfo(5, "enchantmentsT", enchantments
                .entrySet().stream()
                .collect(Collectors.toMap(
                        e -> e.getKey().description().getString(),
                        e -> String.format("%.02f",e.getValue())
                ))
        ));
    }
}
