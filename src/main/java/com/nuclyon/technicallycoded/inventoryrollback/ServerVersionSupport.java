package com.nuclyon.technicallycoded.inventoryrollback;

import com.tcoded.lightlibs.bukkitversion.BukkitVersion;
import com.tcoded.lightlibs.bukkitversion.MCVersion;

/** Resolves the Bukkit API capabilities used by the item codecs for recognized releases. */
final class ServerVersionSupport {

    private ServerVersionSupport() {}

    static BukkitVersion resolve(String serverVersion) {
        if (serverVersion == null) return null;
        // BukkitVersion 0.0.25 predates this patch. Only the reviewed Paper
        // release uses the existing 26.4 PDC codecs and on-disk marker.
        if (serverVersion.endsWith(" (MC: 26.4.1)") && serverVersion.startsWith("26.4.1-")) {
            return BukkitVersion.v26_R6;
        }
        MCVersion minecraftVersion = MCVersion.fromServerVersion(serverVersion);
        return minecraftVersion == null ? null : minecraftVersion.toBukkitVersion();
    }

    static String storageVersion(BukkitVersion capabilities) {
        // Keep the marker written by the fork before BukkitVersion included 26.4.
        return capabilities == BukkitVersion.v26_R6 ? "26.4" : capabilities.name();
    }
}
