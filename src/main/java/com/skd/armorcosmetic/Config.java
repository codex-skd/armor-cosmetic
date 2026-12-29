package com.skd.armorcosmetic;

import com.skd.armorcosmetic.impl.ModConfigs;
import net.minecraftforge.fml.ModLoadingContext;

public class Config {

    public static void registerConfigs(ModLoadingContext context) {
        ModConfigs.registerConfigs(context);
    }
}
