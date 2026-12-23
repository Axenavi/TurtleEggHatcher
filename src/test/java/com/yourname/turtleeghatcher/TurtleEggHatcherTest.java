package com.yourname.turtleeghatcher;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.type.TurtleEgg;
import org.bukkit.entity.Turtle;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TurtleEggHatcherTest {

    private static final int INTERVAL = 100;

    private ServerMock server;
    private WorldMock world;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        world = server.addSimpleWorld("world");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void enable(String config) {
        String all = "check-for-updates: false\nuse-chunk-snapshots: false\ndynamic-scan-interval: false\nscan-interval-ticks: "
                + INTERVAL + "\n" + config;
        MockBukkit.loadWithConfig(TurtleEggHatcher.class, new ByteArrayInputStream(all.getBytes(StandardCharsets.UTF_8)));
    }

    private void placeEggs(int x, int z, int count) {
        world.loadChunk(x >> 4, z >> 4);
        // The test server has no egg counts of its own.
        TurtleEgg eggs = mock(TurtleEgg.class);
        when(eggs.getMaterial()).thenReturn(Material.TURTLE_EGG);
        when(eggs.getEggs()).thenReturn(count);
        when(eggs.clone()).thenReturn(eggs);
        world.getBlockAt(x, 70, z).setBlockData(eggs);
    }

    @Test
    void hatchesOneBabyForEachEgg() {
        enable("");
        placeEggs(5, 5, 3);
        server.getScheduler().performTicks(INTERVAL);

        assertEquals(Material.AIR, world.getBlockAt(5, 70, 5).getType());
        Collection<Turtle> turtles = world.getEntitiesByClass(Turtle.class);
        assertEquals(3, turtles.size());
        assertTrue(turtles.stream().noneMatch(Turtle::isAdult));
    }

    @Test
    void waitsForTheInterval() {
        enable("");
        placeEggs(5, 5, 1);
        server.getScheduler().performTicks(INTERVAL - 1);
        assertEquals(Material.TURTLE_EGG, world.getBlockAt(5, 70, 5).getType());
    }

    @Test
    void keepsScanning() {
        enable("");
        server.getScheduler().performTicks(INTERVAL);
        placeEggs(5, 5, 1);
        server.getScheduler().performTicks(INTERVAL);
        assertEquals(Material.AIR, world.getBlockAt(5, 70, 5).getType());
    }

    @Test
    void onlyScansWithinTheRadius() {
        enable("scan-radius: 32");
        server.addPlayer().teleport(new Location(world, 0, 70, 0));
        placeEggs(5, 5, 1);
        placeEggs(500, 500, 1);
        server.getScheduler().performTicks(INTERVAL);

        assertEquals(Material.AIR, world.getBlockAt(5, 70, 5).getType());
        assertFalse(world.getBlockAt(500, 70, 500).getType().isAir());
    }

    private void reload(String config) throws IOException {
        var folder = server.getPluginManager().getPlugin("TurtleEggHatcher").getDataFolder().toPath();
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("config.yml"), "check-for-updates: false\n" + config);
        server.dispatchCommand(server.getConsoleSender(), "turtleegghatcher reload");
    }

    @Test
    void reloadReplacesTheWaitingScan() throws IOException {
        enable("");
        reload("use-chunk-snapshots: false\ndynamic-scan-interval: false\nscan-interval-ticks: 300");
        placeEggs(5, 5, 1);
        server.getScheduler().performTicks(299);
        assertEquals(Material.TURTLE_EGG, world.getBlockAt(5, 70, 5).getType());
        server.getScheduler().performTicks(1);
        assertEquals(Material.AIR, world.getBlockAt(5, 70, 5).getType());
    }
}
