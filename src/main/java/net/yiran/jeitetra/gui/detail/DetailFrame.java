package net.yiran.jeitetra.gui.detail;

import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** A scrollable column. JEI supplies frame-local coordinates to all widget and input callbacks. */
public final class DetailFrame implements IRecipeWidget, IJeiInputHandler {
    private static final int LINE_HEIGHT = 10;
    private static final int SCROLL_STEP = 6;
    private final ScreenRectangle area;
    private final ToIntFunction<Component> measure;
    private final List<Row> rows = new ArrayList<>();
    private int scroll;

    public DetailFrame(int x, int y, int width, int height) {
        this(new ScreenRectangle(x, y, width, height), Minecraft.getInstance().font::width);
    }

    DetailFrame(ScreenRectangle area, ToIntFunction<Component> measure) {
        this.area = area;
        this.measure = measure;
    }

    public void register(IRecipeExtrasBuilder builder) {
        builder.addWidget(this);
        builder.addInputHandler(this);
    }

    public DetailText add(int indent, DetailText element) {
        rows.add(new Row(indent, measure.applyAsInt(element.text()), element));
        return element;
    }

    public DetailText text(int indent, String text) {
        return add(indent, new DetailText(Component.literal(text)));
    }

    @Override
    public ScreenPosition getPosition() {
        return area.position();
    }

    @Override
    public ScreenRectangle getArea() {
        return area;
    }

    @Override
    public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        var hovered = rowAt(mouseX, mouseY);
        // In 1.20.1 scissor coordinates are absolute, while drawing uses the widget pose.
        var pose = graphics.pose().last().pose();
        int x = Math.round(pose.m30());
        int y = Math.round(pose.m31());
        graphics.enableScissor(x, y, x + area.width(), y + area.height());
        try {
            for (int i = scroll / LINE_HEIGHT; i < rows.size(); i++) {
                int top = i * LINE_HEIGHT - scroll;
                if (top >= area.height()) break;
                var row = rows.get(i);
                int color = row == hovered && row.element.clickable() ? 0xffffcc : 0xffffff;
                graphics.drawString(font, row.element.text(), row.indent, top, color, false);
            }
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
        var row = rowAt(mouseX, mouseY);
        if (row != null) row.element.addTooltip(tooltip, row.indent + row.width > area.width());
    }

    @Override
    public boolean handleInput(double mouseX, double mouseY, IJeiUserInput input) {
        if (input.getKey().getType() != InputConstants.Type.MOUSE) return false;
        var row = rowAt(mouseX, mouseY);
        return row != null && row.element.click(input.getKey().getValue(), input.isSimulate());
    }

    @Override
    public boolean handleMouseScrolled(double mouseX, double mouseY, double delta) {
        if (!contains(mouseX, mouseY) || delta == 0) return false;
        int max = Math.max(0, rows.size() * LINE_HEIGHT - area.height());
        int step = (int) Math.copySign(Math.max(1, Math.round(Math.abs(delta) * SCROLL_STEP)), delta);
        int next = Math.max(0, Math.min(max, scroll - step));
        if (scroll == next) return false;
        scroll = next;
        return true;
    }

    private boolean contains(double x, double y) {
        return x >= 0 && x < area.width() && y >= 0 && y < area.height();
    }

    @Nullable
    private Row rowAt(double x, double y) {
        if (!contains(x, y)) return null;
        int index = ((int) y + scroll) / LINE_HEIGHT;
        if (index >= rows.size()) return null;
        var row = rows.get(index);
        return x >= row.indent && x < row.indent + row.width ? row : null;
    }

    private record Row(int indent, int width, DetailText element) {}
}
