package com.skd.armorcosmetic;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skd.armorcosmetic.impl.InventoryManager;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ArmorCosmetic.MODID)
public class ArmorCosmetic {

    public static final String MODID = "armor_cosmetic";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<MenuType<?>> MENU = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);

    public static final RegistryObject<MenuType<ContainerCosArmor>> typeContainerCosArmor = MENU.register(
            "inventorycosarmor",
            () -> new MenuType<>((id, inv) -> ((InventoryManager) ModObjects.invMan).createContainerClient(id, inv),
                    FeatureFlags.VANILLA_SET));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public ArmorCosmetic(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        MENU.register(modBusGroup);

        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::setup);
        FMLClientSetupEvent.getBus(modBusGroup).addListener(this::setupClient);
        RegisterKeyMappingsEvent.BUS.addListener(this::setupKeyMappings);

        ModConfigs.registerConfigs(context);
        ModPayloads.setupPayloads();
    }

    private void setup(FMLCommonSetupEvent event) {
        ((InventoryManager) ModObjects.invMan).registerEvents();
    }

    private void setupClient(FMLClientSetupEvent event) {
        ((InventoryManager) ModObjects.invMan).registerEventsClient();
        com.skd.armorcosmetic.impl.client.GuiHandler.INSTANCE.registerEvents();
        com.skd.armorcosmetic.impl.client.KeyHandler.INSTANCE.registerEvents();
        com.skd.armorcosmetic.impl.client.PlayerRenderHandler.INSTANCE.registerEvents();
        com.skd.armorcosmetic.impl.client.GuiHandler.INSTANCE.registerMenuScreens();
    }

    private void setupKeyMappings(RegisterKeyMappingsEvent event) {
        com.skd.armorcosmetic.impl.client.KeyHandler.INSTANCE.registerKeyMappings(event::register);
    }
}
