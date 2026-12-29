package com.skd.armorcosmetic.impl;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.brigadier.CommandDispatcher;
import com.skd.armorcosmetic.api.event.CosArmorDeathDrops;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncHiddenFlags;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.LevelResource;

import java.io.File;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InventoryManager {

    protected static final InventoryCosArmor Dummy = new InventoryCosArmor();

    protected static final Random RANDOM = new Random();

    private static MinecraftServer server;

    private static final DateTimeFormatter BACKUP_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    protected final Set<UUID> saveBlocked = ConcurrentHashMap.newKeySet();

    protected final LoadingCache<UUID, InventoryCosArmor> CommonCache = CacheBuilder.newBuilder().build(new CacheLoader<UUID, InventoryCosArmor>() {

        @Override
        public InventoryCosArmor load(UUID key) throws Exception {
            InventoryCosArmor inventory = new InventoryCosArmor();
            inventory.setUpdateListener((inv, slot) -> onInventoryChanged(key, inv, slot));
            inventory.setUpdateListener((inv, modid, identifier) -> onHiddenFlagsChanged(key, inv, modid, identifier));
            loadInventory(key, inventory);
            return inventory;
        }

    });

    /**
     * @return the running logical server, or {@code null} when none is running
     */
    public static MinecraftServer getServer() {
        return server;
    }

    public static boolean checkIdentifier(String modid, String identifier) {
        if (modid == null || modid.isEmpty() || identifier == null || identifier.isEmpty())
            return false;
        return FabricLoader.getInstance().isModLoaded(modid);
    }

    public ContainerCosArmor createContainerClient(int windowId, Inventory invPlayer) {
        throw new UnsupportedOperationException();
    }

    public InventoryCosArmor getCosArmorInventory(UUID uuid) {
        if (uuid == null)
            return Dummy;
        return CommonCache.getUnchecked(uuid);
    }

    public InventoryCosArmor getCosArmorInventoryClient(UUID uuid) {
        throw new UnsupportedOperationException();
    }

    protected File getDataFile(UUID uuid) {
        return new File(getServer().getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile(), uuid + ".cosarmor");
    }

    /**
     * Drops the cosmetic armor of a dying player. Called from the {@code Player#dropEquipment} mixin
     * at HEAD, right before vanilla drops the whole player inventory.
     */
    public void handlePlayerDrops(Player player, ServerLevel level) {
        // Corail Tombstone captures the death drops into its grave but never restores them to the external cosmetic inventory, so dropping them would lose the cosmetic set / turn it into real armor.
        if (player.isEffectiveAi() && !level.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY) && !ModConfigs.CosArmorKeepThroughDeath.get() && !FabricLoader.getInstance().isModLoaded("tombstone")) {
            InventoryCosArmor inv = getCosArmorInventory(player.getUUID());
            if (!CosArmorDeathDrops.EVENT.invoker().allowDrops(player, inv))
                return;
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i).copy();
                if (stack.isEmpty())
                    continue;

                float fX = RANDOM.nextFloat() * 0.75F + 0.125F;
                float fY = RANDOM.nextFloat() * 0.75F;
                float fZ = RANDOM.nextFloat() * 0.75F + 0.125F;
                while (!stack.isEmpty()) {
                    ItemEntity entity = new ItemEntity(level, player.getX() + (double) fX, player.getY() + (double) fY, player.getZ() + (double) fZ, stack.split(RANDOM.nextInt(21) + 10));
                    entity.setDeltaMovement(RANDOM.nextGaussian() * (double) 0.05F, RANDOM.nextGaussian() * (double) 0.05F + (double) 0.2F, RANDOM.nextGaussian() * (double) 0.05F);
                    level.addFreshEntity(entity);
                }

                inv.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    private void handlePlayerLoggedIn(ServerPlayer player) {
        UUID uuid = player.getUUID();
        CommonCache.invalidate(uuid);
        getCosArmorInventory(uuid);

        MinecraftServer currentServer = getServer();
        if (currentServer == null)
            return;

        for (ServerPlayer other : currentServer.getPlayerList().getPlayers()) {
            if (other == player)
                continue;
            UUID otherUuid = other.getUUID();
            InventoryCosArmor inv = getCosArmorInventory(otherUuid);
            sendInventoryTo(player, otherUuid, inv);
        }
        // JOIN fires before the player is added to the player list, so its own data is sent separately.
        sendInventoryTo(player, uuid, getCosArmorInventory(uuid));
    }

    private static void sendInventoryTo(ServerPlayer receiver, UUID uuid, InventoryCosArmor inv) {
        for (int i = 0; i < inv.getSlots(); i++) {
            final int slot = i;
            ModPayloads.sendToPlayer(receiver, ModPayloads.CHANNEL_SYNC_SLOT, buffer -> PayloadSyncCosArmor.encode(new PayloadSyncCosArmor(uuid, inv, slot), buffer));
        }
        inv.forEachHidden((modid, identifier) -> ModPayloads.sendToPlayer(receiver, ModPayloads.CHANNEL_SYNC_FLAG, buffer -> PayloadSyncHiddenFlags.encode(new PayloadSyncHiddenFlags(uuid, inv, modid, identifier), buffer)));
    }

    private void handlePlayerLoggedOut(ServerPlayer player) {
        UUID uuid = player.getUUID();
        InventoryCosArmor inv = CommonCache.getIfPresent(uuid);
        if (inv != null) {
            saveInventory(uuid, inv);
            CommonCache.invalidate(uuid);
        }
    }

    private void handleRegisterCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext, Commands.CommandSelection environment) {
        dispatcher.register(Commands.literal("clearcosarmor").requires(s -> {
            return s.hasPermission(2);
        }).executes(s -> {
            int count = 0;
            ServerPlayer player = s.getSource().getPlayerOrException();
            InventoryCosArmor inv = getCosArmorInventory(player.getUUID());
            for (int i = 0; i < inv.getSlots(); i++)
                count += inv.extractItem(i, Integer.MAX_VALUE, false).getCount();

            final int result = count;
            s.getSource().sendSuccess(() -> Component.translatable("cos.command.clearcosarmor.success.single", result, player.getDisplayName()), true);
            return result;
        }).then(Commands.argument("targets", EntityArgument.players()).executes(s -> {
            int count = 0;
            Collection<ServerPlayer> players = EntityArgument.getPlayers(s, "targets");
            for (ServerPlayer target : players) {
                InventoryCosArmor inv = getCosArmorInventory(target.getUUID());
                for (int i = 0; i < inv.getSlots(); i++)
                    count += inv.extractItem(i, Integer.MAX_VALUE, false).getCount();
            }

            final int result = count;
            if (players.size() == 1)
                s.getSource().sendSuccess(() -> Component.translatable("cos.command.clearcosarmor.success.single", result, players.iterator().next().getDisplayName()), true);
            else
                s.getSource().sendSuccess(() -> Component.translatable("cos.command.clearcosarmor.success.multiple", result, players.size()), true);
            return result;
        })));

        if (!ModConfigs.CosArmorDisableCosHatCommand.get()) {
            dispatcher.register(Commands.literal("coshat").requires(s -> {
                return s.hasPermission(0);
            }).executes(s -> {
                ServerPlayer player = s.getSource().getPlayerOrException();
                InventoryCosArmor inv = getCosArmorInventory(player.getUUID());
                ItemStack stack1 = player.getItemBySlot(EquipmentSlot.MAINHAND);
                ItemStack stack2 = inv.getStackInSlot(3);
                if (stack1.getCount() <= 1) {
                    player.setItemSlot(EquipmentSlot.MAINHAND, stack2);
                    inv.setStackInSlot(3, stack1);
                } else {
                    inv.setStackInSlot(3, stack1.split(1));
                    if (!stack2.isEmpty())
                        player.getInventory().placeItemBackInInventory(stack2);
                }
                return 0;
            }));
        }
    }

    /**
     * Persists the cached cosmetic armor of a player whenever vanilla writes its player data to disk.
     */
    public void handlePlayerSaved(UUID uuid) {
        InventoryCosArmor inv = CommonCache.getIfPresent(uuid);
        if (inv != null)
            saveInventory(uuid, inv);
    }

    private void handleServerStopping(MinecraftServer stoppingServer) {
        ModObjects.logger.debug("Server is stopping... try to save all still loaded CosmeticArmor data");
        CommonCache.asMap().entrySet().forEach(e -> {
            ModObjects.logger.debug("{}", e.getKey());
            saveInventory(e.getKey(), e.getValue());
        });
        CommonCache.invalidateAll();
    }

    protected void loadInventory(UUID uuid, InventoryCosArmor inventory) {
        saveBlocked.remove(uuid);
        if (inventory == Dummy)
            return;
        boolean loadFailed = false;
        try {
            File file;
            if ((file = getDataFile(uuid)).exists()) {
                inventory.deserializeNBT(NbtIo.read(file));
                loadFailed = inventory.hasLoadErrors();
            }
        } catch (Throwable t) {
            ModObjects.logger.error("Failed to load CosmeticArmor data for player {}", uuid, t);
            loadFailed = true;
        }
        if (loadFailed)
            backupDataFile(uuid);
    }

    /**
     * Keeps a copy of data that could not be fully read before it gets overwritten.
     * If the copy fails, saving is blocked for that player so the original file is preserved.
     */
    private void backupDataFile(UUID uuid) {
        try {
            Path source = getDataFile(uuid).toPath();
            String name = source.getFileName() + ".bak-" + LocalDateTime.now().format(BACKUP_TIMESTAMP);
            Path backup = source.resolveSibling(name);
            for (int suffix = 1; Files.exists(backup); suffix++)
                backup = source.resolveSibling(name + "-" + suffix);
            Files.copy(source, backup);
            ModObjects.logger.error("Failed to fully load CosmeticArmor data for player {}; backup saved as {}", uuid, backup.getFileName());
        } catch (Throwable t) {
            saveBlocked.add(uuid);
            ModObjects.logger.error("Failed to back up CosmeticArmor data for player {}; saving is blocked", uuid, t);
        }
    }

    protected void onHiddenFlagsChanged(UUID uuid, InventoryCosArmor inventory, String modid, String identifier) {
        ModPayloads.sendToAllPlayers(ModPayloads.CHANNEL_SYNC_FLAG, buffer -> PayloadSyncHiddenFlags.encode(new PayloadSyncHiddenFlags(uuid, inventory, modid, identifier), buffer));
    }

    protected void onInventoryChanged(UUID uuid, InventoryCosArmor inventory, int slot) {
        ModPayloads.sendToAllPlayers(ModPayloads.CHANNEL_SYNC_SLOT, buffer -> PayloadSyncCosArmor.encode(new PayloadSyncCosArmor(uuid, inventory, slot), buffer));
    }

    public void registerEvents() {
        ServerLifecycleEvents.SERVER_STARTING.register(starting -> server = starting);
        ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> server = null);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, currentServer) -> handlePlayerLoggedIn(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, currentServer) -> handlePlayerLoggedOut(handler.player));

        ServerLifecycleEvents.SERVER_STOPPING.register(this::handleServerStopping);

        CommandRegistrationCallback.EVENT.register(this::handleRegisterCommands);
    }

    public void registerEventsClient() {
        throw new UnsupportedOperationException();
    }

    protected void saveInventory(UUID uuid, InventoryCosArmor inventory) {
        if (inventory == Dummy)
            return;
        if (saveBlocked.contains(uuid)) {
            ModObjects.logger.warn("Skipping CosmeticArmor save for player {} because loading failed and no backup could be created", uuid);
            return;
        }
        Path tempFile = null;
        try {
            Path target = getDataFile(uuid).toPath();
            CompoundTag tag = inventory.serializeNBT();
            tempFile = Files.createTempFile(target.getParent(), target.getFileName() + ".", ".tmp");
            NbtIo.write(tag, tempFile.toFile());
            try {
                Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING);
            }
            tempFile = null;
        } catch (Throwable t) {
            ModObjects.logger.error("Failed to save CosmeticArmor data", t);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (Exception ignored) {
                }
            }
        }
    }

}
