package com.xmcraft.helpsignal.downed;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DownedPlayerTest {

    @Test
    void countdownExpiresAtZero() {
        DownedPlayer player = new DownedPlayer(UUID.randomUUID(), 2);

        assertFalse(player.isExpired());
        player.tick();
        player.tick();

        assertEquals(0, player.getRemainingSeconds());
        assertTrue(player.isExpired());
    }

    @Test
    void countdownNeverGoesBelowZero() {
        DownedPlayer player = new DownedPlayer(UUID.randomUUID(), 1);

        player.tick();
        player.tick();

        assertEquals(0, player.getRemainingSeconds());
    }
}
