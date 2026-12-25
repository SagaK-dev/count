package com.example.restartcountdown;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MovementLockManagerTest {
    private MovementLockManager manager;
    private Player player;
    private Location anchor;
    private YamlConfiguration config;
    private UUID id;

    @BeforeEach
    void setup() {
        Main plugin = mock(Main.class);
        config = new YamlConfiguration();
        when(plugin.getConfig()).thenReturn(config);
        player = mock(Player.class);
        id = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(id);
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        anchor = new Location(world, 10, 70, 10);
        manager = new MovementLockManager(plugin);
    }

    @Test
    void zeroMinutesStillTeleportsWithoutLock() {
        when(player.teleport(anchor)).thenReturn(true);
        manager.startLock(player, anchor, 0, "test");
        verify(player).teleport(anchor);
        assertFalse(config.contains("movement-locks." + id));
    }

    @Test
    void rejectedTeleportDoesNotPersistLock() {
        when(player.teleport(anchor)).thenReturn(false);
        manager.startLock(player, anchor, 1, "test");
        verify(player).teleport(anchor);
        assertFalse(config.contains("movement-locks." + id));
    }

    @Test
    void failedJoinTeleportCannotLeaveBypassForLaterEvent() {
        when(player.teleport(anchor)).thenReturn(true, false);
        manager.startLock(player, anchor, 1, "test");
        assertTrue(config.contains("movement-locks." + id));
        PlayerJoinEvent join = mock(PlayerJoinEvent.class);
        when(join.getPlayer()).thenReturn(player);
        manager.onJoin(join);
        PlayerTeleportEvent later = mock(PlayerTeleportEvent.class);
        when(later.getPlayer()).thenReturn(player);
        when(later.getTo()).thenReturn(anchor.clone().add(1, 0, 0));
        manager.onTeleport(later);
        verify(later).setCancelled(true);
    }
}
