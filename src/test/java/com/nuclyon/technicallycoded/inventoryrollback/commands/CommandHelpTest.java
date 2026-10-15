package com.nuclyon.technicallycoded.inventoryrollback.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import me.danjono.inventoryrollback.config.MessageData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CommandHelpTest {
    private final Commands commands = new Commands(null);

    @BeforeEach void messages() {
        MessageData.setPluginPrefix("");
        MessageData.setNoPermission("Denied");
        MessageData.setError("Invalid command");
    }

    private static class Viewer {
        final List<String> lines = new ArrayList<>();
        final CommandSender sender;
        Viewer(String... permissions) {
            this(false, permissions);
        }
        Viewer(boolean console, String... permissions) {
            Set<String> granted = new HashSet<>();
            for (String permission : permissions) granted.add("inventoryrollbackplus." + permission);
            sender = (CommandSender) Proxy.newProxyInstance(CommandSender.class.getClassLoader(),
                    new Class<?>[]{console ? ConsoleCommandSender.class : Player.class}, (proxy, method, args) -> {
                        if (method.getName().equals("hasPermission")) return granted.contains(args[0]);
                        if (method.getName().equals("sendMessage")) {
                            for (Object arg : args) {
                                if (arg instanceof String) lines.add((String) arg);
                                if (arg instanceof String[]) lines.addAll(Arrays.asList((String[]) arg));
                            }
                            return null;
                        }
                        if (method.getReturnType() == boolean.class) return false;
                        if (method.getName().equals("getName")) return "Console";
                        return null;
                    });
        }
        String text() { return String.join("\n", lines); }
    }

    private void run(Viewer viewer, String... args) {
        commands.onCommand(viewer.sender, null, "irp", args);
    }

    @Test void ordinaryHelpHasNoStaffRowsOrPageHints() {
        Viewer viewer = new Viewer("help", "version");
        run(viewer);
        assertTrue(viewer.text().contains("§a/irp version §8- §7"));
        assertFalse(viewer.text().contains("restore"));
        assertFalse(viewer.text().contains("for more"));
        assertFalse(viewer.text().contains("Staff"));
        assertEquals(new HashSet<>(Arrays.asList("help", "version")), new HashSet<>(commands.onTabComplete(viewer.sender, null, "irp", new String[]{""})));
        assertEquals(Arrays.asList("1"), commands.onTabComplete(viewer.sender, null, "irp", new String[]{"help", ""}));
    }

    @Test void partialStaffHelpUsesTheViewerPermissionAndSeparatePage() {
        Viewer viewer = new Viewer("help", "viewbackups");
        run(viewer, "help");
        assertFalse(viewer.text().contains("restore"));
        assertTrue(viewer.text().contains("/irp help 2"));
        viewer.lines.clear();
        run(viewer, "help", "staff");
        assertTrue(viewer.text().contains("InventoryRollbackPlus Staff"));
        assertTrue(viewer.text().contains("restore [player]"));
        assertFalse(viewer.text().contains("reload"));
        assertFalse(viewer.text().contains("§a/irp help"));
        assertEquals(Arrays.asList("restore", "help"), commands.onTabComplete(viewer.sender, null, "irp", new String[]{""}));
        assertFalse(viewer.text().contains("for more"));
    }

    @Test void numericBoundsAndInvalidPageStayWithinPermittedPages() {
        for (String requested : Arrays.asList("0", "99", "banana")) {
            Viewer viewer = new Viewer("help", "version");
            run(viewer, "help", requested);
            assertTrue(viewer.text().contains("/irp version"));
            assertFalse(viewer.text().contains("Staff"));
        }
    }

    @Test void staffNavigationWithoutStaffPermissionIsDenied() {
        Viewer viewer = new Viewer("help");
        run(viewer, "help", "staff");
        assertEquals(1, viewer.lines.size());
        assertFalse(viewer.text().contains("InventoryRollbackPlus"));
        assertTrue(commands.onTabComplete(viewer.sender, null, "irp", new String[]{"help", "s"}).isEmpty());
    }

    @Test void deniedExecutionAndAliasesDoNotInvokePrivilegedHandlers() {
        for (String alias : Arrays.asList("irp", "ir", "inventoryrollback", "inventoryrollbackplus")) {
            for (String command : Arrays.asList("restore", "forcebackup", "enable", "disable", "reload", "import", "version")) {
                Viewer viewer = new Viewer("help");
                commands.onCommand(viewer.sender, null, alias, new String[]{command});
                assertEquals(1, viewer.lines.size(), alias + " " + command);
                assertFalse(viewer.text().contains("InventoryRollbackPlus"));
            }
        }
    }

    @Test void unknownCommandShowsErrorThenPermittedHelp() {
        Viewer viewer = new Viewer("help", "version");
        run(viewer, "unknown");
        assertTrue(viewer.lines.size() >= 5);
        assertTrue(viewer.text().contains("/irp version"));
        assertFalse(viewer.text().contains("forcebackup"));
    }

    @Test void consoleCanReadPlayerContextStaffHelp() {
        Viewer viewer = new Viewer(true, "help", "viewbackups");
        run(viewer, "help", "staff");
        assertTrue(viewer.text().contains("/irp restore [player]"));
    }
}
