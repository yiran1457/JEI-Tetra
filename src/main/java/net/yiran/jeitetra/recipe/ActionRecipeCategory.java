package net.yiran.jeitetra.recipe;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.registries.ForgeRegistries;
import net.yiran.jeitetra.gui.RenderCache;
import net.yiran.jeitetra.util.Drawables;
import net.yiran.jeitetra.util.ItemUtil;
import se.mickelus.tetra.blocks.workbench.action.ConfigActionImpl;
import se.mickelus.tetra.blocks.workbench.gui.ToolRequirementGui;
import se.mickelus.tetra.properties.PropertyHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"removal", "all"})
public class ActionRecipeCategory extends AbstractRecipeCategory<ConfigActionImpl> {
    public static RecipeType<ConfigActionImpl> recipeType = RecipeType.create("jeitetra", "action", ConfigActionImpl.class);
    // Entity equality uses the numeric id, which can be reused after respawn.
    private final RenderCache<Inventory, ToolLevels> toolLevels = new RenderCache<>(inventory -> new ToolLevels());

    public ActionRecipeCategory(IGuiHelper guiHelper) {
        this(
                Component.translatable("jeitetra.action.title"),
                guiHelper.createDrawableItemLike(ForgeRegistries.ITEMS.getValue(new ResourceLocation("tetra:geode"))),
                150,
                42
        );
    }

    protected ActionRecipeCategory(Component title, IDrawable icon, int width, int height) {
        super(recipeType, title, icon, width, height);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ConfigActionImpl configAction, IFocusGroup iFocusGroup) {
        IRecipeSlotBuilder inputSlotBuilder = builder.addInputSlot(66, 1).setBackground(Drawables.SLOT,0,0);//.setStandardSlotBackground();
        var items = ItemUtil.getItemsFromItemPredicate(configAction.requirement);
        if (items.isEmpty()) return;
        inputSlotBuilder.addItemStacks(items);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ConfigActionImpl recipe, IFocusGroup focuses) {
        builder.addWidget(new ActionHeader(recipe));
    }

    private static final class ToolLevels {
        private final Map<ToolAction, Integer> levels = new HashMap<>();
        private int tick;
        private int inventoryChanges;

        int get(Player player, ToolAction action) {
            int changes = player.getInventory().getTimesChanged();
            if (tick != player.tickCount || inventoryChanges != changes) {
                tick = player.tickCount;
                inventoryChanges = changes;
                levels.clear();
            }
            Integer level = levels.get(action);
            if (level == null) {
                level = PropertyHelper.getPlayerToolLevel(player, action);
                levels.put(action, level);
            }
            return level;
        }
    }

    private final class ActionHeader implements IRecipeWidget {
        private static final ScreenPosition ORIGIN = new ScreenPosition(0, 0);
        private static final Component LOOT_LABEL = Component.translatable("jeitetra.action.loot.info");
        private final Minecraft mc = Minecraft.getInstance();
        private final String lootTable;
        private final ToolRequirementGui tool;
        private final int required;
        private int available = Integer.MIN_VALUE;
        private int generation;
        private List<Component> tooltip;

        ActionHeader(ConfigActionImpl recipe) {
            lootTable = recipe.lootTable.toString();
            if (recipe.requiredTools == null || recipe.requiredTools.levelMap.isEmpty()) {
                tool = null;
                required = 0;
                return;
            }
            var entry = recipe.requiredTools.levelMap.entrySet().iterator().next();
            tool = new ToolRequirementGui(40, 1, entry.getKey());
            required = entry.getValue().intValue();
            tick();
        }

        @Override
        public ScreenPosition getPosition() {
            return ORIGIN;
        }

        @Override
        public void tick() {
            if (tool == null) return;
            var player = mc.player;
            int level = player == null ? 0 : toolLevels.get(player.getInventory()).get(player, tool.getToolAction());
            // Tetra rebuilds the icon even when updateRequirement receives the same levels.
            if (level != available || generation != RenderCache.generation()) {
                available = level;
                generation = RenderCache.generation();
                tool.updateRequirement(required, available);
                tooltip = null;
            }
        }

        @Override
        public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
            if (tool != null && tool.isVisible()) {
                tool.draw(graphics, 0, 0, mc.getWindow().getScreenWidth(), mc.getWindow().getScreenHeight(),
                        (int) mouseX, (int) mouseY, 1);
            }
            graphics.drawString(mc.font, LOOT_LABEL, 1, 20, -1);
            graphics.drawString(mc.font, lootTable, 1, 30, -1);
        }

        @Override
        public void getTooltip(ITooltipBuilder builder, double mouseX, double mouseY) {
            if (tool == null || !tool.isVisible() || mouseX < tool.getX() || mouseX >= tool.getX() + tool.getWidth()
                    || mouseY < tool.getY() || mouseY >= tool.getY() + tool.getHeight()) return;
            if (tooltip == null) {
                tool.updateFocusState(0, 0, (int) mouseX, (int) mouseY);
                tooltip = tool.getTooltipLines();
            }
            if (tooltip != null) builder.addAll(tooltip);
        }
    }
}
