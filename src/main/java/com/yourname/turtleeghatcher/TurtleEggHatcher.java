package com.yourname.turtleeghatcher;

import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.ChunkSnapshot;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.TurtleEgg;
import org.bukkit.entity.Player;
import org.bukkit.entity.Turtle;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class TurtleEggHatcher extends JavaPlugin {

    private static final int BSTATS_ID = 36213;

    private static final int MIN_INTERVAL_TICKS = 20;
    private static final int TICKS_PER_PLAYER = 1000;

    private UpdateCheck updates;
    private BukkitTask nextScan;
    private int scanRadius;
    private int scanIntervalTicks;
    private boolean dynamicScanInterval;
    private boolean useChunkSnapshots;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        new Metrics(this, BSTATS_ID);
        updates = new UpdateCheck(this, "Axenavi/TurtleEggHatcher", "turtleegghatcher.update");
        Bukkit.getPluginManager().registerEvents(updates, this);
        loadSettings();
        getCommand("turtleegghatcher").setExecutor(new ReloadCommand(this, this::reloadSettings));
        scheduleNextScan();
        getLogger().info("Enabled with interval " + scanIntervalTicks + " ticks and "
                + (scanRadius > 0 ? "radius " + scanRadius + " blocks." : "no radius limit."));
    }

    private void loadSettings() {
        scanRadius = getConfig().getInt("scan-radius", 0);
        scanIntervalTicks = Math.max(MIN_INTERVAL_TICKS, getConfig().getInt("scan-interval-ticks", 6000));
        dynamicScanInterval = getConfig().getBoolean("dynamic-scan-interval", true);
        useChunkSnapshots = getConfig().getBoolean("use-chunk-snapshots", true);
        updates.setEnabled(getConfig().getBoolean("check-for-updates", true));
    }

    /** The scan that is already waiting still has the old delay, so it is replaced. */
    private void reloadSettings() {
        nextScan.cancel();
        loadSettings();
        scheduleNextScan();
    }

    /** Schedules one scan at a time, so the delay follows the current player count. */
    private void scheduleNextScan() {
        long delay = scanIntervalTicks;
        if (dynamicScanInterval) {
            delay = Math.max(delay, (long) TICKS_PER_PLAYER * Bukkit.getOnlinePlayers().size());
        }
        nextScan = Bukkit.getScheduler().runTaskLater(this, () -> {
            try {
                scanAllWorlds();
            } finally {
                scheduleNextScan();
            }
        }, delay);
    }

    private void scanAllWorlds() {
        for (World world : Bukkit.getWorlds()) {
            if (world.getEnvironment() != World.Environment.NORMAL) continue;

            // Each chunk is visited once, however many players are nearby.
            for (Chunk chunk : world.getLoadedChunks()) {
                if (!isInRange(chunk)) continue;

                if (useChunkSnapshots) {
                    ChunkSnapshot snapshot = chunk.getChunkSnapshot(false, false, false);
                    int minY = world.getMinHeight();
                    int maxY = world.getMaxHeight();
                    Bukkit.getScheduler().runTaskAsynchronously(this, () -> scanSnapshot(snapshot, world, minY, maxY));
                } else {
                    scanChunk(chunk);
                }
            }
        }
    }

    /** A radius of 0 or less means every loaded chunk is in range. */
    private boolean isInRange(Chunk chunk) {
        if (scanRadius <= 0) return true;

        int minX = chunk.getX() << 4;
        int minZ = chunk.getZ() << 4;
        for (Player player : chunk.getWorld().getPlayers()) {
            Location loc = player.getLocation();
            int dx = distanceToRange(loc.getBlockX(), minX, minX + 15);
            int dz = distanceToRange(loc.getBlockZ(), minZ, minZ + 15);
            if (dx <= scanRadius && dz <= scanRadius) return true;
        }
        return false;
    }

    private static int distanceToRange(int value, int min, int max) {
        return Math.max(0, Math.max(min - value, value - max));
    }

    private void scanSnapshot(ChunkSnapshot snapshot, World world, int minY, int maxY) {
        int baseX = snapshot.getX() << 4;
        int baseZ = snapshot.getZ() << 4;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = minY; y < maxY; y++) {
                    if (snapshot.getBlockType(x, y, z) != Material.TURTLE_EGG) continue;
                    if (!isEnabled()) return;

                    int blockX = baseX + x;
                    int blockY = y;
                    int blockZ = baseZ + z;
                    Bukkit.getScheduler().runTask(this, () -> hatchEgg(world, blockX, blockY, blockZ));
                }
            }
        }
    }

    private void scanChunk(Chunk chunk) {
        World world = chunk.getWorld();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = world.getMinHeight(); y < world.getMaxHeight(); y++) {
                    Block block = chunk.getBlock(x, y, z);
                    if (block.getType() == Material.TURTLE_EGG) {
                        hatchEgg(world, block.getX(), block.getY(), block.getZ());
                    }
                }
            }
        }
    }

    private void hatchEgg(World world, int x, int y, int z) {
        // The chunk may have unloaded, or the egg may be gone, since the snapshot was taken.
        if (!world.isChunkLoaded(x >> 4, z >> 4)) return;
        Block block = world.getBlockAt(x, y, z);
        if (!(block.getBlockData() instanceof TurtleEgg eggData)) return;

        int eggs = eggData.getEggs();
        block.setType(Material.AIR);
        for (int i = 0; i < eggs; i++) {
            Location spot = block.getLocation().add(0.3 + i * 0.13, 0, 0.5);
            world.spawn(spot, Turtle.class, Turtle::setBaby);
        }
    }
}
