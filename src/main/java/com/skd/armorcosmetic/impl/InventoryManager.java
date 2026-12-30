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
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.skd.armorcosmetic.api.event.CosArmorDeathDrops;
import com.skd.armorcosmetic.impl.inventory.ContainerCosArmor;
import com.skd.armorcosmetic.impl.inventory.InventoryCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncCosArmor;
import com.skd.armorcosmetic.impl.network.payload.PayloadSyncHiddenFlags;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.SaveToFile;
import net.minecraftforge.event.server.ServerStoppingEvent;
import com.skd.armorcosmetic.impl.network.ModPayloads;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.server.ServerLifecycleHooks;

public class InventoryManager {

    protected static final InventoryCosArmor Dummy = new InventoryCosArmor();
    protected static final Random RANDOM = new Random();
    private static final DateTimeFormatter BACKUP_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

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

    public static boolean checkIdentifier(String modid, String identifier) {
        if (modid == null || modid.isEmpty() || identifier == null || identifier.isEmpty()) {
            return false;
        }
        return ModList.isLoaded(modid);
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
        return ServerLifecycleHooks.getCurrentServer()
                .getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile()
                .toPath().resolve(uuid.toString() + ".cosarmor").toFile();
    }

    private void handlePlayerDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        // Corail Tombstone captures LivingDropsEvent drops into its grave but never restores them to the external cosmetic inventory, so dropping them would lose the cosmetic set / turn it into real armor.
        if (player.isEffectiveAi()
                && !(player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel
                && serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY))
                && !ModConfigs.CosArmorKeepThroughDeath.get()
                && !ModList.isLoaded("tombstone")) {
            InventoryCosArmor inv = getCosArmorInventory(player.getUUID());
            if (CosArmorDeathDrops.BUS.post(new CosArmorDeathDrops(player, inv))) return;
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i).copy();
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
                    event.getDrops().add(itemEntity);
                }

                inv.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }

    private void sendInventoryTo(ServerPlayer target, UUID owner, InventoryCosArmor inventory) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ModPayloads.sendToPlayer(target,
                    new PayloadSyncCosArmor(owner, inventory, i));
        }
        inventory.forEachHidden((modid, identifier) -> {
            ModPayloads.sendToPlayer(target,
                    new PayloadSyncHiddenFlags(owner, inventory, modid, identifier));
        });
    }

    private void handlePlayerLoggedIn(PlayerLoggedInEvent event) {
        CommonCache.invalidate(event.getEntity().getUUID());
        getCosArmorInventory(event.getEntity().getUUID());

        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            InventoryCosArmor ownInventory = getCosArmorInventory(serverPlayer.getUUID());
            for (ServerPlayer otherPlayer : ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers()) {
                UUID otherUUID = otherPlayer.getUUID();
                if (otherPlayer != serverPlayer) {
                    sendInventoryTo(serverPlayer, otherUUID, getCosArmorInventory(otherUUID));
                }
                sendInventoryTo(otherPlayer, serverPlayer.getUUID(), ownInventory);
            }
        }
    }

    private void handlePlayerLoggedOut(PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        InventoryCosArmor inventory = CommonCache.getIfPresent(uuid);
        if (inventory != null) {
            saveInventory(uuid, inventory);
            CommonCache.invalidate(uuid);
        }
    }

    private void handleRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("clearcosarmor")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> clearCosArmorForSelf(ctx))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> clearCosArmorForTargets(ctx))));

        if (!ModConfigs.CosArmorDisableCosHatCommand.get()) {
            event.getDispatcher().register(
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
            ItemStack hat = mainHand.copyWithCount(1);
            ItemStack remaining = mainHand.copyWithCount(mainHand.getCount() - 1);
            player.setItemSlot(EquipmentSlot.MAINHAND, remaining);
            inventory.setStackInSlot(3, hat);
            if (!cosmeticHead.isEmpty()) {
                player.getInventory().placeItemBackInInventory(cosmeticHead, Prediction.SERVER_ONLY);
            }
        }
        return 0;
    }

    private void handleSaveToFile(SaveToFile event) {
        UUID uuid = UUID.fromString(event.getPlayerUUID());
        InventoryCosArmor inventory = CommonCache.getIfPresent(uuid);
        if (inventory != null) {
            saveInventory(uuid, inventory);
        }
    }

    private void handleServerStopping(ServerStoppingEvent event) {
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
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                inventory.deserializeNBT(server.registryAccess(), NbtIo.read(file.toPath()));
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
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            CompoundTag tag = inventory.serializeNBT(server.registryAccess());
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
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server.isDedicatedServer()) {
            ModPayloads.sendToAllPlayers(new PayloadSyncHiddenFlags(uuid, inventory, modid, identifier));
        } else {
            server.getPlayerList().getPlayers().forEach(player -> ModPayloads.sendToPlayer(player,
                    new PayloadSyncHiddenFlags(uuid, inventory, modid, identifier)));
        }
    }

    protected void onInventoryChanged(UUID uuid, InventoryCosArmor inventory, int slot) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server.isDedicatedServer()) {
            ModPayloads.sendToAllPlayers(new PayloadSyncCosArmor(uuid, inventory, slot));
        } else {
            server.getPlayerList().getPlayers().forEach(player -> ModPayloads.sendToPlayer(player,
                    new PayloadSyncCosArmor(uuid, inventory, slot)));
        }
    }

    public void registerEvents() {
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(this::handlePlayerLoggedIn);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(this::handlePlayerLoggedOut);
        PlayerEvent.SaveToFile.BUS.addListener(this::handleSaveToFile);
        LivingDropsEvent.BUS.addListener(Priority.HIGH, this::handlePlayerDrops);
        RegisterCommandsEvent.BUS.addListener(this::handleRegisterCommands);
        ServerStoppingEvent.BUS.addListener(this::handleServerStopping);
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
