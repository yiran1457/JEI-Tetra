package net.yiran.jeitetra.ingredient.renderer;

import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.effect.ItemEffectLangManager;
import net.yiran.jeitetra.gui.RenderCache;
import net.yiran.jeitetra.gui.RenderLabel;
import se.mickelus.tetra.effect.ItemEffect;

import java.util.List;

public class ItemEffectRecipeIngredientRenderer implements IIngredientRenderer<ItemEffect> {
    public static final ItemEffectRecipeIngredientRenderer INSTANCE = new ItemEffectRecipeIngredientRenderer();
    private final RenderCache<ItemEffect, RenderLabel> titles = new RenderCache<>(effect ->
            RenderLabel.of(effect.getKey(), ItemEffectLangManager.instance.getNameOrId(effect)));

    @Override
    public int getHeight() {
        return 12;
    }

    @Override
    public int getWidth() {
        return 55;
    }

    @Override
    public void render(GuiGraphics guiGraphics, ItemEffect itemEffect) {
        titles.get(itemEffect).drawTitle(guiGraphics, getWidth());
    }

    @Override
    @SuppressWarnings("removal")
    public List<Component> getTooltip(ItemEffect itemEffect, TooltipFlag tooltipFlag) {
        var effect = itemEffect.getKey();
        return List.of(
                Component.translatable(ItemEffectLangManager.instance.getName(itemEffect)),
                Component.literal(effect)
        );
    }
}
