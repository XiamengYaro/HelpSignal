package com.xmcraft.helpsignal;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.WorldMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import com.xmcraft.helpsignal.downed.DownedPlayer;
import com.xmcraft.helpsignal.utils.SafetyUtil;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityDamageEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HelpSignalPluginTest {

    private ServerMock server;
    private WorldMock world;
    private HelpSignalPlugin plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        world = server.addSimpleWorld("world");
        plugin = MockBukkit.load(HelpSignalPlugin.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void adminSosUsesConfiguredFormatAndOnlyNotifiesAdmins() {
        PlayerMock sender = addPlayer("Sender", "helpsignal.use");
        PlayerMock admin = addPlayer("Admin", "helpsignal.use", "helpsignal.admin");
        PlayerMock observer = addPlayer("Observer", "helpsignal.use");

        plugin.getConfig().set(
                "help.admin-format",
                "&cCUSTOM &e%player% &7at &f%world% %x% %y% %z%"
        );

        assertTrue(server.dispatchCommand(sender, "sos admin"));

        String adminMessage = plain(admin.nextComponentMessage());
        assertTrue(adminMessage.contains("CUSTOM Sender"));
        assertTrue(adminMessage.contains("world"));
        observer.assertNoMoreSaid();
    }

    @Test
    void normalSosIncludesOptionalMessage() {
        PlayerMock sender = addPlayer("Sender", "helpsignal.use");
        PlayerMock observer = addPlayer("Observer", "helpsignal.use");

        plugin.getConfig().set("help.format", "&cHELP &e%player% &7%message%");

        assertTrue(server.dispatchCommand(sender, "sos need a boat"));

        String message = plain(observer.nextComponentMessage());
        assertTrue(message.contains("HELP Sender"));
        assertTrue(message.contains("need a boat"));
    }

    @Test
    void sosTabCompletesAdminSubcommand() {
        PlayerMock sender = addPlayer("Sender", "helpsignal.use");

        List<String> completions = plugin.getCommand("sos")
                .tabComplete(sender, "sos", new String[]{""});

        assertEquals(List.of("admin"), completions);
    }

    @Test
    void missingUpgradeMessagesFallBackToBundledDefaults() {
        plugin.getConfig().set("messages.downed-title", null);
        plugin.getConfigManager().reload();

        String message = plugin.getConfigManager().getMessage("downed-title");

        assertFalse(message.contains("消息未找到"));
        assertTrue(message.contains("重伤"));
    }

    @Test
    void fatalDamageInDisabledWorldIsNotSwallowed() {
        PlayerMock player = addPlayer("Player", "helpsignal.downed.use");
        plugin.getConfig().set("downed.enabled-worlds", List.of("other"));
        player.setHealth(1.0);

        EntityDamageEvent event = new EntityDamageEvent(
                player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK,
                4.0
        );
        server.getPluginManager().callEvent(event);

        assertFalse(event.isCancelled());
        assertFalse(plugin.getDownedManager().isDowned(player));
    }

    @Test
    void downedPlayerCannotBreakBlocks() {
        PlayerMock player = addPlayer("Player", "helpsignal.downed.use");
        assertTrue(plugin.getDownedManager().triggerDowned(player));

        Block block = world.getBlockAt(0, world.getSpawnLocation().getBlockY(), 0);
        block.setType(Material.STONE);

        assertTrue(player.simulateBlockBreak(block).isCancelled());
    }

    @Test
    void downedPlayerCannotTeleportAway() {
        PlayerMock player = addPlayer("Player", "helpsignal.downed.use");
        Location before = player.getLocation().clone();
        assertTrue(plugin.getDownedManager().triggerDowned(player));

        assertFalse(player.teleport(before.clone().add(10, 0, 0)));
        assertEquals(before.getX(), player.getLocation().getX());
        assertEquals(before.getZ(), player.getLocation().getZ());
    }

    @Test
    void rescueCompletesAndRestoresMovement() {
        plugin.getConfig().set("downed.rescue-time", 1);
        plugin.getConfig().set("downed.require-line-of-sight", false);
        PlayerMock target = addPlayer("Target", "helpsignal.downed.use");
        PlayerMock rescuer = addPlayer("Rescuer", "helpsignal.rescue");
        Location location = world.getSpawnLocation().clone().add(0.5, 0, 0.5);
        target.teleport(location);
        rescuer.teleport(location);

        assertTrue(plugin.getDownedManager().triggerDowned(target));
        assertTrue(plugin.getDownedManager().startRescue(rescuer, target));

        server.getScheduler().performTicks(25);

        assertFalse(plugin.getDownedManager().isDowned(target));
        assertEquals(0.2f, target.getWalkSpeed());
        assertTrue(plain(rescuer.nextComponentMessage()).contains("Target"));
    }

    @Test
    void movingAwayCancelsRescueWithoutErasingDownedState() {
        plugin.getConfig().set("downed.rescue-time", 5);
        plugin.getConfig().set("downed.require-line-of-sight", false);
        PlayerMock target = addPlayer("Target", "helpsignal.downed.use");
        PlayerMock rescuer = addPlayer("Rescuer", "helpsignal.rescue");
        Location location = world.getSpawnLocation().clone().add(0.5, 0, 0.5);
        target.teleport(location);
        rescuer.teleport(location);

        assertTrue(plugin.getDownedManager().triggerDowned(target));
        assertTrue(plugin.getDownedManager().startRescue(rescuer, target));

        rescuer.teleport(location.clone().add(10, 0, 0));
        server.getScheduler().performTicks(2);

        assertTrue(plugin.getDownedManager().isDowned(target));
        DownedPlayer data = plugin.getDownedManager().getDownedPlayer(target.getUniqueId());
        assertFalse(data.isRescuing());
    }

    @Test
    void quitPersistsRemainingCountdown() {
        plugin.getConfig().set("downed.death-countdown", 5);
        PlayerMock player = addPlayer("Player", "helpsignal.downed.use");

        assertTrue(plugin.getDownedManager().triggerDowned(player));
        server.getScheduler().performTicks(20);
        plugin.getDownedManager().handleQuit(player);

        assertFalse(plugin.getDownedManager().isDowned(player));
        int remaining = plugin.getDownedManager().loadDownedSeconds(player.getUniqueId());
        assertTrue(remaining > 0 && remaining < 5);

        plugin.getDownedManager().restoreDowned(player, remaining);
        assertTrue(plugin.getDownedManager().isDowned(player));
    }

    @Test
    void countdownExpiryClearsDownedState() {
        plugin.getConfig().set("downed.death-countdown", 1);
        PlayerMock player = addPlayer("Player", "helpsignal.downed.use");

        assertTrue(plugin.getDownedManager().triggerDowned(player));
        server.getScheduler().performTicks(21);

        assertFalse(plugin.getDownedManager().isDowned(player));
        assertEquals(0.0, player.getHealth());
        assertEquals(0, plugin.getDownedManager().getActiveCount());
    }

    @Test
    void unstuckFindsConfiguredSafeSupport() {
        Location origin = new Location(world, 20, 70, 20);
        world.getBlockAt(20, 69, 20).setType(Material.STONE);
        world.getBlockAt(20, 70, 20).setType(Material.AIR);
        world.getBlockAt(20, 71, 20).setType(Material.AIR);

        SafetyUtil.Result result = plugin.getSafetyUtil().findSafeLocation(origin);

        assertEquals(SafetyUtil.Outcome.SAFE, result.outcome());
        assertEquals(20.5, result.location().getX());
        assertEquals(70.0, result.location().getY());
        assertEquals(20.5, result.location().getZ());
    }

    private PlayerMock addPlayer(String name, String... permissions) {
        PlayerMock player = server.addPlayer(name);
        for (String permission : permissions) {
            player.addAttachment(plugin, permission, true);
        }
        player.recalculatePermissions();
        return player;
    }

    private String plain(net.kyori.adventure.text.Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }
}
