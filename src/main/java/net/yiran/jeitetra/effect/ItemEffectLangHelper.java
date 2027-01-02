package net.yiran.jeitetra.effect;

import net.yiran.jeitetra.util.I18nWrapper;
import se.mickelus.tetra.effect.ItemEffect;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class ItemEffectLangHelper {
    private static final Pattern WORD_BOUNDARY = Pattern.compile("([a-z])([A-Z])");

    public static String resourceName(String key) {
        return WORD_BOUNDARY.matcher(key).replaceAll("$1_$2").toLowerCase(Locale.ROOT);
    }

    public static List<String> prefixs = Arrays.asList(
            "tetra.stats.",
            "tetra.stats.toolbelt.",
            "tetra.stats.bow.",
            "tetra.stats.holo.",
            "tetra.stats.tool."
    );
    public static List<String> suffixs = Arrays.asList(
            ".tooltip",
            ".tooltip_short"
    );

    public static String getDisplayKey(ItemEffect itemEffect) {
        var effect = itemEffect.getKey();
        var effect3 = resourceName(effect);
        for (var prefix : prefixs) {
            if (I18nWrapper.exists(prefix + effect)) {
                return prefix + effect;
            }
            if (I18nWrapper.exists(prefix + effect3)) {
                return prefix + effect3;
            }
        }
        return "tetra.stats." + effect;
    }

    public static String getDescKey(ItemEffect itemEffect) {
        var effect = itemEffect.getKey();
        String ownKey = "jeitetra.effect." + effect + ".desc";
        if (I18nWrapper.exists(ownKey)) return ownKey;
        var effect3 = resourceName(effect);
        for (var prefix : prefixs) {
            for (var suffix : suffixs) {
                if (I18nWrapper.exists(prefix + effect + suffix)) {
                    return prefix + effect + suffix;
                }
                if (I18nWrapper.exists(prefix + effect3 + suffix)) {
                    return prefix + effect3 + suffix;
                }
            }
        }
        return ownKey;
    }
}
