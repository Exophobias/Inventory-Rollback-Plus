package com.nuclyon.technicallycoded.inventoryrollback.commands.inventoryrollback;

import com.nuclyon.technicallycoded.inventoryrollback.InventoryRollbackPlus;
import com.nuclyon.technicallycoded.inventoryrollback.commands.IRPCommand;
import me.danjono.inventoryrollback.config.MessageData;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;

/** Permission-filtered help; inventory access keeps its player requirement in RestoreSubCmd. */
public class HelpSubCmd extends IRPCommand {
    private static final int PAGE_SIZE = 8;
    private static final String[][] PLAYER = {
        {"help", "help [page|staff]", "Show permitted commands"},
        {"version", "version", "Show plugin information and version"}
    };
    private static final String[][] STAFF = {
        {"viewbackups", "restore [player]", "Open the inventory history viewer"},
        {"forcebackup", "forcebackup <all|player> [player]", "Save online player inventories"},
        {"enable", "enable", "Enable inventory logging"},
        {"disable", "disable", "Disable inventory logging"},
        {"reload", "reload", "Reload configuration"},
        {"import", "import confirm", "Import legacy inventory history"}
    };

    public HelpSubCmd(InventoryRollbackPlus mainIn) {
        super(mainIn);
    }

    @Override
    public void onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        sendHelp(sender, args.length > 1 ? args[1] : "1");
    }

    public void sendHelp(CommandSender sender) {
        sendHelp(sender, "1");
    }

    public List<String> helpPages(CommandSender sender) {
        if (!sender.hasPermission("inventoryrollbackplus.help")) return new ArrayList<>();
        List<String> pages = new ArrayList<>();
        int count = pageCount(permitted(sender, PLAYER)) + pageCount(permitted(sender, STAFF));
        for (int page = 1; page <= count; page++) pages.add(Integer.toString(page));
        if (!permitted(sender, STAFF).isEmpty()) pages.add("staff");
        return pages;
    }

    private List<String[]> permitted(CommandSender sender, String[][] entries) {
        List<String[]> visible = new ArrayList<>();
        for (String[] entry : entries) {
            if (sender.hasPermission("inventoryrollbackplus." + entry[0])) visible.add(entry);
        }
        return visible;
    }

    private int pageCount(List<String[]> entries) {
        return (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE;
    }

    private void sendHelp(CommandSender sender, String requested) {
        if (!sender.hasPermission("inventoryrollbackplus.help")) {
            sender.sendMessage(MessageData.getPluginPrefix() + MessageData.getNoPermission());
            return;
        }
        List<String[]> players = permitted(sender, PLAYER);
        List<String[]> staff = permitted(sender, STAFF);
        int playerPages = pageCount(players);
        int total = playerPages + pageCount(staff);
        int page;
        if ("staff".equalsIgnoreCase(requested)) {
            if (staff.isEmpty()) {
                sender.sendMessage(MessageData.getPluginPrefix() + MessageData.getNoPermission());
                return;
            }
            page = playerPages + 1;
        } else {
            try {
                page = Integer.parseInt(requested);
            } catch (NumberFormatException invalid) {
                sender.sendMessage("§cInvalid help page.");
                page = 1;
            }
        }
        page = Math.max(1, Math.min(Math.max(1, total), page));
        boolean staffPage = page > playerPages;
        List<String[]> entries = staffPage ? staff : players;
        int offset = ((staffPage ? page - playerPages : page) - 1) * PAGE_SIZE;
        sender.sendMessage("§8---------- §aInventoryRollbackPlus" + (staffPage ? " Staff" : "")
                + (total > 1 ? " §8(§f" + page + "§8/§f" + total + "§8)" : "") + " §8----------");
        for (int i = offset; i < Math.min(offset + PAGE_SIZE, entries.size()); i++) {
            String[] entry = entries.get(i);
            sender.sendMessage("§a/irp " + entry[1] + " §8- §7" + entry[2]);
        }
        sender.sendMessage(page < total
                ? "§8---------- §a/irp help " + (page + 1) + " §7for more §8----------"
                : "§8----------------------------------------");
    }
}
