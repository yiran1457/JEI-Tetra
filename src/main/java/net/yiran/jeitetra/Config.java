package net.yiran.jeitetra;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Arrays;
import java.util.List;

public class Config
{
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.ConfigValue<Boolean> JeiSubtypeScrollItem;
    public static final ModConfigSpec.ConfigValue<Boolean> OutputReplacementItem;
    public static final ModConfigSpec.ConfigValue<Boolean> ShowAllEffects;
    public static final ModConfigSpec.ConfigValue<Boolean> ShowAllMaterials;
    public static final ModConfigSpec.ConfigValue<Boolean> ShowAllImprovements;
    public static final ModConfigSpec.ConfigValue<Boolean> FilterEmptyReplacement;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> JeiSubtypeModularItem;

    static {
        JeiSubtypeScrollItem = BUILDER
                .define("JeiSubtypeScrollItem", true);
        OutputReplacementItem = BUILDER
                .define("OutputReplacementItem", true);
        ShowAllEffects = BUILDER
                .define("ShowAllEffects", true);
        ShowAllMaterials = BUILDER
                .define("ShowAllMaterials", false);
        ShowAllImprovements = BUILDER
                .define("ShowAllImprovements", false);
        FilterEmptyReplacement = BUILDER
                .define("FilterEmptyReplacement", true);
        JeiSubtypeModularItem = BUILDER
                .defineListAllowEmpty("JeiSubtypeModularItem", Arrays.asList(
                        "tetra:modular_toolbelt",
                        "tetra:modular_double",
                        "tetra:modular_bow",
                        "tetra:modular_crossbow",
                        "tetra:modular_shield",
                        "tetra:modular_single",
                        "tetra:modular_sword"
                ), String::new, String.class::isInstance);
        SPEC = BUILDER.build();
    }
}
