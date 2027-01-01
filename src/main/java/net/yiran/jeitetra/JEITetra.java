package net.yiran.jeitetra;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.yiran.jeitetra.effect.ItemEffectLangManager;
import org.slf4j.Logger;

@Mod(value = JEITetra.MODID, dist = Dist.CLIENT)
@SuppressWarnings({"all", "removal"})
public class JEITetra {
    public static final String MODID = "jeitetra";
    private static final Logger LOGGER = LogUtils.getLogger();
    public static boolean TMRVLOAD;

    public JEITetra(IEventBus modEventBus, ModContainer container) {
        modEventBus.addListener(ItemEffectLangManager.instance::onReload);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        TMRVLOAD = ModList.get().isLoaded("toomanyrecipeviewers");
    }


}
