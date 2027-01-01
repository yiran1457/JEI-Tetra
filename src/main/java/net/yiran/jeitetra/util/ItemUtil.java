package net.yiran.jeitetra.util;

import net.minecraft.advancements.critereon.ItemCustomDataPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.List;

public class ItemUtil {
    @Nullable
    public static List<ItemStack> getItemsFromItemPredicate(@Nullable ItemPredicate itemPredicate) {
        if (itemPredicate == null || itemPredicate.items().isEmpty()) return null;
        var components = itemPredicate.components().asPatch();
        var customData = itemPredicate.subPredicates().get(ItemSubPredicates.CUSTOM_DATA);
        return itemPredicate.items().get().stream()
                .map(item -> {
                    var stack = new ItemStack(item, 1, components);
                    if (customData instanceof ItemCustomDataPredicate nbt)
                        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt.value().tag()));
                    return stack;
                })
                .toList();
    }
}
