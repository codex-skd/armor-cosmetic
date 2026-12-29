package com.skd.armorcosmetic;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.skd.armorcosmetic.impl.ModConfigs;
import com.skd.armorcosmetic.impl.ModObjects;
import com.skd.armorcosmetic.impl.client.GuiHandler;
import com.skd.armorcosmetic.impl.client.KeyHandler;
import com.skd.armorcosmetic.impl.client.PlayerRenderHandler;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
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
            () -> IForgeMenuType.create((windowId, inv, data) -> ModObjects.invMan.createContainerClient(windowId, inv)));

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }

    public ArmorCosmetic() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        MENU.register(modBus);

        modBus.addListener(this::setup);
        modBus.addListener(this::setupClient);
        if (FMLEnvironment.dist.isClient()) {
            modBus.addListener(this::setupKeyMappings);
        }
        ModConfigs.registerConfigs(ModLoadingContext.get());
        ModPayloads.setupPayloads();
    }

    private void setup(FMLCommonSetupEvent event) {
        ModObjects.invMan.registerEvents();
    }

    private void setupClient(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ModObjects.invMan.registerEventsClient();
            GuiHandler.INSTANCE.registerEvents();
            KeyHandler.INSTANCE.registerEvents();
            PlayerRenderHandler.INSTANCE.registerEvents();
            GuiHandler.INSTANCE.registerMenuScreens();
        });
    }

    private void setupKeyMappings(RegisterKeyMappingsEvent event) {
        KeyHandler.INSTANCE.registerKeyMappings(event::register);
    }
}
