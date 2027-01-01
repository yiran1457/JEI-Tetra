package net.yiran.jeitetra.itemsubtype;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.TetraRegistries;
import se.mickelus.tetra.items.modular.IModularItem;

public class ModularSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
    public static final ModularSubtypeInterpreter INSTANCE = new ModularSubtypeInterpreter();

    @Override
    public Object getSubtypeData(ItemStack itemStack, UidContext uidContext) {
        var subtype = getLegacyStringSubtypeInfo(itemStack, uidContext);
        return subtype.isEmpty() ? null : subtype;
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack itemStack, UidContext uidContext) {
        if (!itemStack.has(TetraRegistries.modularData.get())) return "";
        if (itemStack.getItem() instanceof IModularItem modularItem) {
            return String.join("", modularItem.getAllModules(itemStack)
                    .stream().map(v -> v.getSlot() + v.getVariantData(itemStack).key)
                    .toArray(String[]::new));
        }
        return "";
    }
}
