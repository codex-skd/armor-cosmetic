package com.skd.armorcosmetic.impl;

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

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.skd.armorcosmetic.api.event.CosArmorDeathDrops;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncHiddenFlags;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;

public class InventoryManager {

    protected static final InventoryCosArmor Dummy = new InventoryCosArmor();
    protected static final Random RANDOM = new Random();
    private static final DateTimeFormatter BACKUP_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private static MinecraftServer server;

    protected final Set<UUID> saveBlocked = ConcurrentHashMap.newKeySet();

    protected final LoadingCache<UUID, InventoryCosArmor> CommonCache = CacheBuilder.newBuilder()
            .build(new CacheLoader<>() {
                @Override
                public InventoryCosArmor load(UUID uuid) {
                    InventoryCosArmor inventory = new InventoryCosArmor();
                    loadInventory(uuid, inventory);
                    inventory.setUpdateListener((InventoryCosArmor.ContentsChangeListener) (inv, slot) -> onInventoryChanged(uuid, inv, slot));
                    inventory.setUpdateListener((InventoryCosArmor.HiddenFlagsChangeListener) (inv, modid, identifier) -> onHiddenFlagsChanged(uuid, inv, modid, identifier));
                    return inventory;
                }
            });

    public InventoryManager() {
    }

    /**
     * @return the running logical server, or {@code null} when none is running
     */
    public static MinecraftServer getServer() {
        return server;
    }

    public static boolean checkIdentifier(String modid, String identifier) {
        if (modid == null || modid.isEmpty() || identifier == null || identifier.isEmpty()) {
            return false;
        }
        return FabricLoader.getInstance().isModLoaded(modid);
    }

    public ContainerCosArmor createContainerClient(int id, Inventory playerInventory) {
        throw new UnsupportedOperationException();
    }

    public InventoryCosArmor getCosArmorInventory(UUID uuid) {
        if (uuid == null) {
            return Dummy;
        }
        return CommonCache.getUnchecked(uuid);
    }

    public InventoryCosArmor getCosArmorInventoryClient(UUID uuid) {
        throw new UnsupportedOperationException();
    }

    protected File getDataFile(UUID uuid) {
        return getServer()
                .getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile()
                .toPath().resolve(uuid.toString() + ".cosarmor").toFile();
    }

    /**
     * Drops the cosmetic armor of a dying player. Called from the {@code Player#dropEquipment} mixin
     * at HEAD, right before vanilla drops the whole player inventory.
     */
    public void handlePlayerDrops(Player player, ServerLevel level) {
        try {
            if (!player.isEffectiveAi()) return;
            if (level.getGameRules().get(GameRules.KEEP_INVENTORY)) return;
            if (ModConfigs.CosArmorKeepThroughDeath.get()) return;
            // Corail Tombstone captures death drops into its grave but never restores them to the
            // external cosmetic inventory, so dropping them would lose the cosmetic set.
            if (FabricLoader.getInstance().isModLoaded("tombstone")) return;

            if (player instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof ContainerCosArmor) {
                serverPlayer.doCloseContainer();
            }

            InventoryCosArmor inventory = getCosArmorInventory(player.getUUID());
            if (!CosArmorDeathDrops.EVENT.invoker().allowDrops(player, inventory)) return;

            for (int i = 0; i < inventory.getSlots(); i++) {
                ItemStack stack = inventory.getStackInSlot(i).copy();
                if (stack.isEmpty()) continue;

                float f1 = RANDOM.nextFloat() * 0.75F + 0.125F;
                float f2 = RANDOM.nextFloat() * 0.75F;
                float f3 = RANDOM.nextFloat() * 0.75F + 0.125F;

                while (!stack.isEmpty()) {
                    ItemEntity itemEntity = new ItemEntity(
                            player.level(),
                            player.getX() + f1,
                            player.getY() + f2,
                            player.getZ() + f3,
                            stack.split(RANDOM.nextInt(21) + 10));
                    itemEntity.setDeltaMovement(
                            RANDOM.nextGaussian() * 0.05,
                            RANDOM.nextGaussian() * 0.05 + 0.2,
                            RANDOM.nextGaussian() * 0.05);
                    level.addFreshEntity(itemEntity);
                }

                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        } catch (Exception e) {
            ModObjects.logger.error("Error handling CosmeticArmor player drops", e);
        }
    }

    /**
     * Persists the cached cosmetic armor of a player whenever vanilla writes its player data to disk.
     */
    public void onPlayerSaved(UUID uuid) {
        InventoryCosArmor inventory = CommonCache.getIfPresent(uuid);
        if (inventory != null) {
            saveInventory(uuid, inventory);
        }
    }

    private void sendInventoryTo(ServerPlayer target, UUID owner, InventoryCosArmor inventory) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ServerPlayNetworking.send(target,
                    new PayloadSyncCosArmor(owner, inventory, i));
        }
        inventory.forEachHidden((modid, identifier) -> {
            ServerPlayNetworking.send(target,
                    new PayloadSyncHiddenFlags(owner, inventory, modid, identifier));
        });
    }

    private void handlePlayerLoggedIn(ServerPlayer serverPlayer) {
        UUID uuid = serverPlayer.getUUID();
        CommonCache.invalidate(uuid);
        getCosArmorInventory(uuid);

        MinecraftServer currentServer = getServer();
        if (currentServer == null) return;

        InventoryCosArmor ownInventory = getCosArmorInventory(uuid);
        for (ServerPlayer otherPlayer : currentServer.getPlayerList().getPlayers()) {
            if (otherPlayer == serverPlayer) continue;
            UUID otherUUID = otherPlayer.getUUID();
            sendInventoryTo(serverPlayer, otherUUID, getCosArmorInventory(otherUUID));
            sendInventoryTo(otherPlayer, uuid, ownInventory);
        }
        // JOIN fires before the player is added to the player list, so its own data is sent separately.
        sendInventoryTo(serverPlayer, uuid, ownInventory);
    }

    private void handlePlayerLoggedOut(ServerPlayer serverPlayer) {
        UUID uuid = serverPlayer.getUUID();
        InventoryCosArmor inventory = CommonCache.getIfPresent(uuid);
        if (inventory != null) {
            saveInventory(uuid, inventory);
            CommonCache.invalidate(uuid);
        }
    }

    private void handleRegisterCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext,
            Commands.CommandSelection selection) {
        dispatcher.register(
                Commands.literal("clearcosarmor")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> clearCosArmorForSelf(ctx))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> clearCosArmorForTargets(ctx))));

        if (!ModConfigs.CosArmorDisableCosHatCommand.get()) {
            dispatcher.register(
                    Commands.literal("coshat")
                            .requires(Commands.hasPermission(Commands.LEVEL_ALL))
                            .executes(ctx -> setCosHat(ctx)));
        }
    }

    private int clearCosArmorForSelf(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        int count = 0;
        InventoryCosArmor inventory = getCosArmorInventory(player.getUUID());
        for (int i = 0; i < inventory.getSlots(); i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) {
                count++;
                inventory.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
        final int finalCount = count;
        ctx.getSource().sendSuccess(() -> Component.translatable("cos.command.clearcosarmor.success.single", finalCount, player.getDisplayName()), true);
        return finalCount;
    }

    private int clearCosArmorForTargets(CommandContext<CommandSourceStack> ctx) {
        Collection<ServerPlayer> players;
        try {
            players = EntityArgument.getPlayers(ctx, "targets");
        } catch (Exception e) {
            return 0;
        }
        int totalCount = 0;
        for (ServerPlayer player : players) {
            InventoryCosArmor inventory = getCosArmorInventory(player.getUUID());
            for (int i = 0; i < inventory.getSlots(); i++) {
                if (!inventory.getStackInSlot(i).isEmpty()) {
                    totalCount++;
                    inventory.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        }
        final int count = totalCount;
        ctx.getSource().sendSuccess(() -> Component.translatable("cos.command.clearcosarmor.success.multiple", count, players.size()), true);
        return totalCount;
    }

    private int setCosHat(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        InventoryCosArmor inventory = getCosArmorInventory(player.getUUID());
        ItemStack mainHand = player.getItemBySlot(EquipmentSlot.MAINHAND);
        ItemStack cosmeticHead = inventory.getStackInSlot(3);
        if (mainHand.getCount() <= 1) {
            player.setItemSlot(EquipmentSlot.MAINHAND, cosmeticHead);
            inventory.setStackInSlot(3, mainHand);
        } else {
            ItemStack newHat = mainHand.copyWithCount(1);
            mainHand.shrink(1);
            player.setItemSlot(EquipmentSlot.MAINHAND, mainHand);
            inventory.setStackInSlot(3, newHat);
            if (!cosmeticHead.isEmpty()) {
                player.getInventory().placeItemBackInInventory(cosmeticHead, Prediction.SERVER_ONLY);
            }
        }
        return 0;
    }

    private void handleServerStopping(MinecraftServer stoppingServer) {
        ModObjects.logger.debug("Server is stopping... try to save all still loaded CosmeticArmor data");
        CommonCache.asMap().forEach((uuid, inventory) -> saveInventory(uuid, inventory));
        CommonCache.invalidateAll();
    }

    protected void loadInventory(UUID uuid, InventoryCosArmor inventory) {
        saveBlocked.remove(uuid);
        if (inventory == Dummy) return;
        boolean loadFailed = false;
        File file = null;
        try {
            file = getDataFile(uuid);
            if (file.exists()) {
                MinecraftServer currentServer = getServer();
                inventory.deserializeNBT(currentServer.registryAccess(), NbtIo.read(file.toPath()));
                if (inventory.hasLoadErrors()) {
                    loadFailed = true;
                }
            }
        } catch (Exception e) {
            ModObjects.logger.error("Failed to load CosmeticArmor data for player {}", uuid, e);
            loadFailed = true;
        }
        if (loadFailed) {
            try {
                if (file == null) {
                    file = getDataFile(uuid);
                }
                if (!file.exists()) {
                    throw new IllegalStateException("Original CosmeticArmor file does not exist");
                }
                Path source = file.toPath();
                String timestamp = LocalDateTime.now().format(BACKUP_TIMESTAMP);
                Path backup = source.resolveSibling(file.getName() + ".bak-" + timestamp);
                int suffix = 1;
                while (Files.exists(backup)) {
                    backup = source.resolveSibling(file.getName() + ".bak-" + timestamp + "-" + suffix);
                    suffix++;
                }
                Files.copy(source, backup);
                ModObjects.logger.error("Failed to fully load CosmeticArmor data for player {}; backup saved as {}", uuid, backup.getFileName());
            } catch (Exception backupError) {
                saveBlocked.add(uuid);
                ModObjects.logger.error("Failed to back up CosmeticArmor data for player {}; saving is blocked", uuid, backupError);
            }
        }
    }

    protected void saveInventory(UUID uuid, InventoryCosArmor inventory) {
        if (saveBlocked.contains(uuid)) {
            ModObjects.logger.warn("Skipping CosmeticArmor save for player {} because loading failed and no backup could be created", uuid);
            return;
        }
        Path tempFile = null;
        try {
            File file = getDataFile(uuid);
            Path target = file.toPath();
            MinecraftServer currentServer = getServer();
            CompoundTag tag = inventory.serializeNBT(currentServer.registryAccess());
            tempFile = Files.createTempFile(target.getParent(), file.getName() + ".", ".tmp");
            NbtIo.write(tag, tempFile);
            try {
                Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING);
            }
            tempFile = null;
        } catch (Exception e) {
            ModObjects.logger.error("Failed to save CosmeticArmor data", e);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (Exception ignored) {
                }
            }
        }
    }

    protected void onHiddenFlagsChanged(UUID uuid, InventoryCosArmor inventory, String modid, String identifier) {
        MinecraftServer currentServer = getServer();
        currentServer.getPlayerList().getPlayers().forEach(player ->
                ServerPlayNetworking.send(player, new PayloadSyncHiddenFlags(uuid, inventory, modid, identifier)));
    }

    protected void onInventoryChanged(UUID uuid, InventoryCosArmor inventory, int slot) {
        MinecraftServer currentServer = getServer();
        currentServer.getPlayerList().getPlayers().forEach(player ->
                ServerPlayNetworking.send(player, new PayloadSyncCosArmor(uuid, inventory, slot)));
    }

    public void registerEvents() {
        ServerLifecycleEvents.SERVER_STARTING.register(starting -> InventoryManager.server = starting);
        ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> InventoryManager.server = null);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, currentServer) -> handlePlayerLoggedIn(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, currentServer) -> handlePlayerLoggedOut(handler.player));

        ServerLifecycleEvents.SERVER_STOPPING.register(this::handleServerStopping);

        CommandRegistrationCallback.EVENT.register(this::handleRegisterCommands);
    }

    public void registerEventsClient() {
    }

    // Helper inner interfaces
    @FunctionalInterface
    public interface ContentsChangeListener {
        void onInventoryChanged(InventoryCosArmor inventory, int slot);
    }

    @FunctionalInterface
    public interface HiddenFlagsChangeListener {
        void onHiddenFlagsChanged(InventoryCosArmor inventory, String modid, String identifier);
    }
}
