package com.skd.armorcosmetic.api.event;

import com.skd.armorcosmetic.api.inventory.CAStacksBase;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Player;

/**
 * Called on the server when a player dies and its cosmetic armor contents are about to be dropped.
 * <p>
 * Listeners are registered on {@link #EVENT}. Returning {@code false} from any listener cancels the
 * cosmetic drops, leaving the cosmetic stacks inside the player inventory; returning {@code true}
 * (the default) lets the drop proceed. Listeners are invoked in registration order and the first
 * veto wins.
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
