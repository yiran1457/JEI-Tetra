package net.yiran.jeitetra.recipe;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.yiran.jeitetra.gui.RenderCache;
import net.yiran.jeitetra.gui.RenderLabel;
import net.yiran.jeitetra.ingredient.ImprovementDataIngredient;
import net.yiran.jeitetra.ingredient.ItemEffectIngredient;
import net.yiran.jeitetra.ingredient.MaterialDataIngredient;
import net.yiran.jeitetra.material.MaterialDataHelper;
import net.yiran.jeitetra.gui.detail.TetraDetails;
import net.yiran.jeitetra.util.Drawables;
import net.yiran.jeitetra.util.ModuleData;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemModuleMajor;

import java.util.Arrays;

public class ModuleRecipeCategory extends AbstractRecipeCategory<ModuleData> {
    public static RecipeType<ModuleData> recipeType = RecipeType.create("jeitetra", "module", ModuleData.class);
    private final RenderCache<ModuleData, RenderLabel> titles = new RenderCache<>(recipe ->
            RenderLabel.of(recipe.variantData().key, ItemModule.getName(recipe.itemModule().getUnlocalizedName(), recipe.variantData().key)));

    public ModuleRecipeCategory(IGuiHelper guiHelper) {
        super(recipeType, Component.translatable("jeitetra.module.title"),
                guiHelper.createDrawableItemLike(ForgeRegistries.ITEMS.getValue(new ResourceLocation("tetra:earthpiercer"))), 175, 200);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder iRecipeLayoutBuilder, ModuleData moduleData, IFocusGroup iFocusGroup) {
        if (moduleData.variantData().effects != null)
            iRecipeLayoutBuilder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
                    .addIngredients(ItemEffectIngredient.INSTANCE, moduleData.variantData().effects.getValues().stream().toList());
        var data = MaterialDataHelper.INSTANCE.getMaterialData(moduleData.variantData().key);
        if(moduleData.itemModule() instanceof ItemModuleMajor moduleMajor){
            iRecipeLayoutBuilder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
                    .addIngredients(ImprovementDataIngredient.INSTANCE, Arrays.stream(moduleMajor.improvements).toList());

        }
        if (data != null)
            iRecipeLayoutBuilder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                    .addIngredient(MaterialDataIngredient.INSTANCE, data);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ModuleData recipe, IFocusGroup focuses) {
        TetraDetails.variant(recipe.variantData()).register(builder);
    }

    @Override
    public void draw(ModuleData recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        Drawables.drawDetailBackground(guiGraphics);
        var glyphData = recipe.variantData().glyph;
        int tint = glyphData.tint;
        var size = recipe.itemModule() instanceof ItemModuleMajor ? 16 : 8;
        guiGraphics.setColor((tint >> 16 & 255) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f, 1);
        guiGraphics.blit(
                glyphData.textureLocation,
                16 - size / 2, 12 - size / 2, 0,
                glyphData.textureX, glyphData.textureY,
                size, size, 256, 256
        );
        guiGraphics.setColor(1, 1, 1, 1);
        titles.get(recipe).drawTitle(guiGraphics, getWidth());
        super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
    }

}
