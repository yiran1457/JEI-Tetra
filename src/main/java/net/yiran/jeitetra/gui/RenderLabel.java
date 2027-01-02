package net.yiran.jeitetra.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Pre-measured text drawn with the same two passes for recipe titles and list icons. */
public record RenderLabel(String text, float width, int color) {
    public static RenderLabel of(String key, String text) {
        float width = Minecraft.getInstance().font.getSplitter().stringWidth(text);
        return new RenderLabel(text, width, (key.hashCode() & 0x00FFFFFF) | 0xCC000000);
    }

    public static RenderLabel initial(String key, String text) {
        return of(key, firstLetter(text));
    }

    static String firstLetter(String text) {
        int start = 0;
        while (start + 1 < text.length() && text.charAt(start) == '§') start += 2;
        if (start == text.length()) return "?";
        return Character.toString(Character.toUpperCase(text.codePointAt(start)));
    }

    public void drawTitle(GuiGraphics graphics, int areaWidth) {
        draw(graphics, (areaWidth - width) / 2 - 0.1, 2, null);
    }

    public void drawInitial(GuiGraphics graphics, @Nullable ResourceLocation background) {
        draw(graphics, 8.4 - width / 2, 4.4, background);
    }

    private void draw(GuiGraphics graphics, double x, double y, @Nullable ResourceLocation background) {
        var pose = graphics.pose();
        var font = Minecraft.getInstance().font;
        pose.pushPose();
        try {
            if (background != null) {
                pose.translate(0.5, 0.5, 0);
                graphics.blit(background, 0, 0, 0, 52, 0, 15, 15, 256, 256);
                x -= 0.5;
                y -= 0.5;
            }
            pose.translate(x, y, 0);
            graphics.drawString(font, text, 0, 0, color, false);
            pose.translate(-0.4, -0.4, 0);
            graphics.drawString(font, text, 0, 0, -1, false);
        } finally {
            pose.popPose();
        }
    }
}
