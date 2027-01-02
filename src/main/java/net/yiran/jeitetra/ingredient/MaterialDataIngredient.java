package net.yiran.jeitetra.ingredient;

import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.gui.RenderCache;
import net.yiran.jeitetra.gui.RenderLabel;
import net.yiran.jeitetra.material.MaterialDataHelper;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.module.data.MaterialData;

import java.util.List;

@SuppressWarnings({"all", "removal"})
public class MaterialDataIngredient implements BasicIngredient<MaterialData> {
    public static MaterialDataIngredient INSTANCE = new MaterialDataIngredient();
    private static final ResourceLocation MATERIAL = new ResourceLocation("tetra", "material");
    private final RenderCache<MaterialData, RenderLabel> initials = new RenderCache<>(data ->
            RenderLabel.initial(data.key, getDisplayName(data)));
    private final RenderCache<MaterialData, List<Component>> tooltips = new RenderCache<>(data -> List.of(
            Component.translatable(MaterialDataHelper.INSTANCE.getMaterialKey(data)),
            Component.translatable(MaterialDataHelper.INSTANCE.getMaterialCategoryKey(data))));

    @Override
    public String getDisplayName(MaterialData materialData) {
        return MaterialDataHelper.INSTANCE.getMaterialName(materialData);
    }

    @Override
    public String getUniqueId(MaterialData materialData, UidContext uidContext) {
        return materialData.key;
    }

    @Override
    public ResourceLocation getResourceLocation(MaterialData materialData) {
        return MATERIAL;
    }

    @Override
    public MaterialData copyIngredient(MaterialData materialData) {
        return materialData;
    }

    @Override
    public String getErrorInfo(@Nullable MaterialData materialData) {
        if (materialData == null) {
            return "materialData is null";
        }
        return "materialData error with " + materialData.key;
    }

    @Override
    public void render(GuiGraphics guiGraphics, MaterialData materialData) {
        initials.get(materialData).drawInitial(guiGraphics, null);
    }

    @Override
    public List<Component> getTooltip(MaterialData materialData, TooltipFlag tooltipFlag) {
        return tooltips.get(materialData);
    }

    @Override
    public Class<? extends MaterialData> getIngredientClass() {
        return MaterialData.class;
    }
}
