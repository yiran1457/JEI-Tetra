package net.yiran.jeitetra.ingredient.renderer;

import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.gui.RenderCache;
import net.yiran.jeitetra.gui.RenderLabel;
import net.yiran.jeitetra.material.MaterialDataHelper;
import se.mickelus.tetra.module.data.MaterialData;

import java.util.List;

public class MaterialRecipeIngredientRenderer implements IIngredientRenderer<MaterialData> {
    public static final MaterialRecipeIngredientRenderer INSTANCE = new MaterialRecipeIngredientRenderer();
    private final RenderCache<MaterialData, RenderLabel> titles = new RenderCache<>(data ->
            RenderLabel.of(data.key, MaterialDataHelper.INSTANCE.getMaterialName(data)));

    @Override
    public int getHeight() {
        return 12;
    }

    @Override
    public int getWidth() {
        return 55;
    }

    @Override
    public void render(GuiGraphics guiGraphics, MaterialData materialData) {
        titles.get(materialData).drawTitle(guiGraphics, getWidth());
    }

    @Override
    @SuppressWarnings("removal")
    public List<Component> getTooltip(MaterialData materialData, TooltipFlag tooltipFlag) {
        return List.of(
                Component.translatable(MaterialDataHelper.INSTANCE.getMaterialKey(materialData)),
                Component.translatable(MaterialDataHelper.INSTANCE.getMaterialCategoryKey(materialData))
        );
    }
}
