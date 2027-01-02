package net.yiran.jeitetra.gui.detail;

import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.yiran.jeitetra.compat.ExtendEnchantCompat;
import net.yiran.jeitetra.effect.ItemEffectLangManager;
import net.yiran.jeitetra.ingredient.ImprovementDataIngredient;
import net.yiran.jeitetra.ingredient.ItemEffectIngredient;
import net.yiran.jeitetra.util.I18nWrapper;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.data.AspectData;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.VariantData;

import java.util.Arrays;

/** Maps Tetra stats to rows. The header and ingredient slots stay in the recipe category. */
public final class TetraDetails {
    private static final String STAT = "tetra.holo.craft.materials.stat.";
    private final DetailFrame frame = new DetailFrame(0, 25, 175, 175);

    private TetraDetails() {}

    public static DetailFrame material(MaterialData data) {
        var details = new TetraDetails();
        details.stat("durability", data.durability);
        details.stat("primary", data.primary);
        details.stat("secondary", data.secondary);
        details.stat("tertiary", data.tertiary);
        details.stat("toolLevel", data.toolLevel);
        details.stat("toolEfficiency", data.toolEfficiency);
        details.stat("experienceCost", data.experienceCost);
        details.stat("integrityGain", data.integrityGain);
        details.stat("integrityCost", data.integrityCost);
        if (data.requiredTools != null && !data.requiredTools.levelMap.isEmpty()) {
            details.heading("requiredTools");
            data.requiredTools.levelMap.forEach((tool, level) ->
                    details.entry(I18nWrapper.get("tetra.tool." + tool.name()), level));
        }
        details.attributes("attributes", data.attributes);
        details.effects("effects", data.effects);
        details.aspects("aspects", data.aspects);
        if (data.improvements != null && !data.improvements.isEmpty()) {
            details.heading("improvements");
            data.improvements.forEach(details::improvement);
        }
        ExtendEnchantCompat.addMaterialData(details.frame, data);
        return details.frame;
    }

    /** Both module variants and improvements use VariantData. */
    public static DetailFrame variant(VariantData data) {
        var details = new TetraDetails();
        details.stat("durability", data.durability);
        details.stat("magicCapacity", data.magicCapacity);
        details.stat("integrity", data.integrity);
        var tools = data.tools;
        if (tools != null && !tools.getValues().isEmpty()) {
            details.heading("hasTools");
            tools.getValues().forEach(tool -> details.entry(I18nWrapper.get("tetra.tool." + tool.name()),
                    "[ " + tools.getLevel(tool) + " , " + tools.getEfficiency(tool) + " ]"));
        }
        details.attributes("attributesT", data.attributes);
        details.effects("effectsT", data.effects);
        details.aspects("aspectsT", data.aspects);
        ExtendEnchantCompat.addVariantData(details.frame, data);
        return details.frame;
    }

    private void stat(String key, Number value) {
        if (value == null || value.doubleValue() == 0) return;
        frame.text(5, I18nWrapper.get(STAT + key) + " : " + value);
    }

    private void heading(String key) {
        frame.text(5, I18nWrapper.get(STAT + key));
    }

    private DetailText entry(String name, Object value) {
        return frame.text(10, name + " : " + value);
    }

    private void attributes(String key, Multimap<Attribute, AttributeModifier> attributes) {
        if (attributes == null || attributes.isEmpty()) return;
        heading(key);
        attributes.forEach((attribute, modifier) -> {
            double amount = modifier.getAmount();
            String color = amount > 0 ? "§a" : "§4";
            String value = modifier.getOperation() == AttributeModifier.Operation.ADDITION
                    ? color + amount : color + amount * 100 + "%";
            String nameKey = attribute.getDescriptionId();
            entry(I18nWrapper.get(nameKey), value).tooltipIfPresent(nameKey + ".desc");
        });
    }

    private void aspects(String key, AspectData aspects) {
        if (aspects == null || aspects.levelMap.isEmpty()) return;
        heading(key);
        aspects.levelMap.forEach((aspect, level) ->
                entry(I18nWrapper.get("tetra.aspect." + aspect.getKey()), level.intValue()));
    }

    private void effects(String key, EffectData effects) {
        if (effects == null || effects.getValues().isEmpty()) return;
        heading(key);
        var lang = ItemEffectLangManager.instance;
        for (var effect : effects.getValues()) {
            String name = I18nWrapper.exists(lang.getNameKey(effect)) ? lang.getName(effect) : effect.getKey();
            String value = "[ " + (float) effects.getLevel(effect) + " , " + effects.getEfficiency(effect) + " ]";
            var row = entry(name, value).jei(ItemEffectIngredient.INSTANCE, effect);
            String descKey = lang.getDescKey(effect);
            describe(row, effect.getKey(), I18nWrapper.exists(descKey) ? I18nWrapper.getWithDefParam(descKey) : "");
        }
    }

    private void improvement(String key, int level) {
        var row = entry(I18nWrapper.get("tetra.improvement." + key + ".name"), level);
        String description = IModularItem.getImprovementDescription(key);
        describe(row, key, description.equals("tetra.improvement." + key + ".description") ? "" : description);
        // A material can reference an improvement absent from this pack. Never link to a different level.
        DataManager.instance.improvementData.getData().values().stream().flatMap(Arrays::stream)
                .filter(data -> key.equals(data.key) && level == data.level)
                .findFirst().ifPresent(data -> row.jei(ImprovementDataIngredient.INSTANCE, data));
    }

    private static void describe(DetailText row, String id, String description) {
        I18nWrapper.post(description).lines().forEach(line -> row.tooltip(Component.literal(line)));
        row.tooltip(Component.literal(id).withStyle(ChatFormatting.DARK_GRAY));
    }
}
