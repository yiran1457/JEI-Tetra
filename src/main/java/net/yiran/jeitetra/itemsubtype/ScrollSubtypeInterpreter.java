package net.yiran.jeitetra.itemsubtype;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.blocks.scroll.ScrollData;

import java.util.ArrayList;
import java.util.List;

public class ScrollSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
    public static final ScrollSubtypeInterpreter INSTANCE = new ScrollSubtypeInterpreter();
    public static final List<ItemStack> STACKS = new ArrayList<>();
    @Override
    public Object getSubtypeData(ItemStack itemStack, UidContext uidContext) {
        var subtype = getLegacyStringSubtypeInfo(itemStack, uidContext);
        return subtype.isEmpty() ? null : subtype;
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack itemStack, UidContext uidContext) {
        var data = ScrollData.getOrEmpty(itemStack);
        if (data == ScrollData.EMPTY) return "";
        STACKS.add(itemStack);
        return data.key();
    }
}
