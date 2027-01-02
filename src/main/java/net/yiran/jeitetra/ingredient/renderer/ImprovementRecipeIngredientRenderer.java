package net.yiran.jeitetra.ingredient.renderer;

import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.gui.RenderCache;
import net.yiran.jeitetra.gui.RenderLabel;
import net.yiran.jeitetra.util.I18nWrapper;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.data.ImprovementData;

import java.util.List;

public class ImprovementRecipeIngredientRenderer implements IIngredientRenderer<ImprovementData> {
    public static ImprovementRecipeIngredientRenderer INSTANCE = new ImprovementRecipeIngredientRenderer();
    private final RenderCache<ImprovementData, List<Component>> tooltips = new RenderCache<>(data -> List.of(
            Component.literal(IModularItem.getImprovementName(data.key, data.level)), Component.literal(data.key)));
    private final RenderCache<ImprovementData, RenderLabel> titles = new RenderCache<>(data ->
            RenderLabel.of(data.key, I18nWrapper.get(IModularItem.getImprovementName(data.key, data.level))));

    @Override
    public int getHeight() {
        return 12;
    }

    @Override
    public int getWidth() {
        return 55;
    }

    @Override
    public void render(GuiGraphics guiGraphics, ImprovementData improvementData) {
        titles.get(improvementData).drawTitle(guiGraphics, getWidth());
    }

    @Override
    @SuppressWarnings("removal")
    public List<Component> getTooltip(ImprovementData improvementData, TooltipFlag tooltipFlag) {
        return tooltips.get(improvementData);
    }

}
