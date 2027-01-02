package net.yiran.jeitetra.gui.detail;

import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.network.chat.Component;
import net.yiran.jeitetra.TetraPlugin;
import net.yiran.jeitetra.util.I18nWrapper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** A single line. Tooltip lines and click actions can be configured independently. */
public final class DetailText {
    private final Component text;
    private final List<Component> tooltip = new ArrayList<>();
    private Runnable leftClick;
    private Runnable rightClick;

    public DetailText(Component text) {
        this.text = text;
    }

    public Component text() {
        return text;
    }

    public DetailText tooltip(Component... lines) {
        tooltip.addAll(List.of(lines));
        return this;
    }

    public DetailText tooltipIfPresent(String translationKey) {
        if (I18nWrapper.exists(translationKey)) {
            tooltip(Component.translatable(translationKey));
        }
        return this;
    }

    public DetailText onClick(Runnable action) {
        leftClick = action;
        return this;
    }

    public DetailText onRightClick(Runnable action) {
        rightClick = action;
        return this;
    }

    /** Left click shows recipes, right click shows uses for any registered JEI ingredient. */
    public <T> DetailText jei(IIngredientType<T> type, T ingredient) {
        return onClick(() -> TetraPlugin.showRecipes(RecipeIngredientRole.OUTPUT, type, ingredient))
                .onRightClick(() -> TetraPlugin.showRecipes(RecipeIngredientRole.INPUT, type, ingredient));
    }

    void addTooltip(ITooltipBuilder builder, boolean clipped) {
        if (clipped) builder.add(text);
        builder.addAll(tooltip);
    }

    boolean clickable() {
        return leftClick != null || rightClick != null;
    }

    boolean click(int button, boolean simulate) {
        Runnable action = switch (button) {
            case GLFW.GLFW_MOUSE_BUTTON_LEFT -> leftClick;
            case GLFW.GLFW_MOUSE_BUTTON_RIGHT -> rightClick;
            default -> null;
        };
        if (action == null) return false;
        if (!simulate) action.run();
        return true;
    }
}
