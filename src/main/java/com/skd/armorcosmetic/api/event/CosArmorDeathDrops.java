package com.skd.armorcosmetic.api.event;

import com.skd.armorcosmetic.api.inventory.CAStacksBase;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.bus.CancellableEventBus;
import net.minecraftforge.eventbus.api.event.RecordEvent;
import net.minecraftforge.eventbus.api.event.characteristic.Cancellable;

public record CosArmorDeathDrops(Player getEntityPlayer, CAStacksBase getCAStacks) implements Cancellable, RecordEvent {

    public static final CancellableEventBus<CosArmorDeathDrops> BUS = CancellableEventBus.create(CosArmorDeathDrops.class);
}
