package com.skd.armorcosmetic.api.event;

import com.skd.armorcosmetic.api.inventory.CAStacksBase;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;

/**
 * This event is fired whenever a player dies and the associated CAStacks is about to be dropped. <br>
 * <br>
 * <p>
 * {@code player} contains the instance of EntityPlayer for the event.<br>
 * {@code stacks} contains the instance of CAStacks for the player.<br>
 * <br>
 * Listeners are registered on {@link #EVENT}. <br>
 * If a listener returns {@code false}, the CAStacks for the player will not be altered and nothing will be added to the drops.<br>
 * <br>
 * Listeners are invoked in registration order and the first veto wins.
 */
public final class CosArmorDeathDrops {

    public static final Event<Callback> EVENT = EventFactory.createArrayBacked(Callback.class, callbacks -> (player, stacks) -> {
        for (Callback callback : callbacks) {
            if (!callback.allowDrops(player, stacks)) {
                return false;
            }
        }
        return true;
    });

    private CosArmorDeathDrops() {
    }

    @FunctionalInterface
    public interface Callback {

        /**
         * @param player the dying player
         * @param stacks the cosmetic armor stacks of the dying player
         * @return {@code false} to cancel the cosmetic armor drops
         */
        boolean allowDrops(Player player, CAStacksBase stacks);
    }

}
