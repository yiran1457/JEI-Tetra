package net.yiran.jeitetra.util;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import se.mickelus.tetra.module.data.MaterialData;

import javax.annotation.Nullable;
import java.util.List;

public class ItemUtil {
    public static List<ItemStack> getMaterialItems(MaterialData data) {
        return data.material == null ? List.of() : getItemsFromItemPredicate(data.material.getPredicate());
    }

    public static List<ItemStack> getItemsFromItemPredicate(@Nullable ItemPredicate itemPredicate) {
        if (itemPredicate == null) return List.of();
        if (itemPredicate.items != null) {
            if (itemPredicate.nbt == null || itemPredicate.nbt.equals(NbtPredicate.ANY) || itemPredicate.nbt.tag == null) {
                return itemPredicate.items.stream()
                        .map(ItemStack::new)
                        .toList();
            } else {
                return itemPredicate.items.stream()
                        .map(item -> {
                            var stack = new ItemStack(item);
                            stack.setTag(itemPredicate.nbt.tag.copy());
                            return stack;
                        })
                        .toList();
            }
        } else if (itemPredicate.tag != null) {
            return List.of(Ingredient.of(itemPredicate.tag).getItems());
        }
        return List.of();
    }
}
