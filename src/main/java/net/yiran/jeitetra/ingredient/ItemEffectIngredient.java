package net.yiran.jeitetra.ingredient;

import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.effect.ItemEffectLangManager;
import net.yiran.jeitetra.effect.ItemEffectLangHelper;
import net.yiran.jeitetra.gui.RenderCache;
import net.yiran.jeitetra.gui.RenderLabel;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.GuiTextures;

import java.util.List;

@SuppressWarnings({"all", "removal"})
public class ItemEffectIngredient implements BasicIngredient<ItemEffect> {
    public static ItemEffectIngredient INSTANCE = new ItemEffectIngredient();
    private final RenderCache<ItemEffect, Icon> icons = new RenderCache<>(this::prepareIcon);
    private final RenderCache<ItemEffect, List<Component>> tooltips = new RenderCache<>(effect -> List.of(
            Component.translatable(ItemEffectLangManager.instance.getNameKey(effect)),
            Component.literal(effect.getKey())));

    @Override
    public String getDisplayName(ItemEffect itemEffect) {
        return ItemEffectLangManager.instance.getName(itemEffect);
    }

    @Override
    public String getUniqueId(ItemEffect itemEffect, UidContext uidContext) {
        return itemEffect.getKey();
    }

    @Override
    public ResourceLocation getResourceLocation(ItemEffect itemEffect) {
        String name = ItemEffectLangHelper.resourceName(itemEffect.getKey());
        if (name.contains(":")) {
            return new ResourceLocation(name);
        }
        return new ResourceLocation("tetra", name);
    }

    @Override
    public ItemEffect copyIngredient(ItemEffect itemEffect) {
        return itemEffect;
    }

    @Override
    public String getErrorInfo(@Nullable ItemEffect itemEffect) {
        if (itemEffect == null) {
            return "itemEffect is null";
        }
        return "itemEffect error with " + itemEffect.getKey();
    }

    @Override
    public void render(GuiGraphics guiGraphics, ItemEffect itemEffect) {
        var icon = icons.get(itemEffect);
        if (icon.initial == null) {
            guiGraphics.blit(icon.texture, 0, 0, 0, 0, 0, 16, 16, 16, 16);
            return;
        }
        icon.initial.drawInitial(guiGraphics, GuiTextures.workbench);
    }

    private Icon prepareIcon(ItemEffect effect) {
        var texture = getResourceLocation(ItemEffectLangHelper.resourceName(effect.getKey()));
        if (Minecraft.getInstance().getResourceManager().getResource(texture).isPresent()) {
            return new Icon(texture, null);
        }
        String name = ItemEffectLangManager.instance.getNameOrId(effect);
        return new Icon(texture, RenderLabel.initial(effect.getKey(), name));
    }

    private record Icon(ResourceLocation texture, @Nullable RenderLabel initial) {}

    public ResourceLocation getResourceLocation(String name) {
        if (name.contains(":")) {
            return new ResourceLocation("jeitetra", "textures/effects/" + name.replace(":", "/") + ".png");
        }
        return new ResourceLocation("jeitetra", "textures/effects/tetra/" + name + ".png");
    }

    @Override
    public List<Component> getTooltip(ItemEffect itemEffect, TooltipFlag tooltipFlag) {
        return tooltips.get(itemEffect);
    }

    @Override
    public Class<? extends ItemEffect> getIngredientClass() {
        return ItemEffect.class;
    }
}
