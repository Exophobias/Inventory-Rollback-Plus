package com.nuclyon.technicallycoded.inventoryrollback;

import com.tcoded.lightlibs.bukkitversion.BukkitVersion;
import com.tcoded.lightlibs.bukkitversion.MCVersion;

/** Resolves the Bukkit API capabilities used by the item codecs for recognized releases. */
final class ServerVersionSupport {

    private ServerVersionSupport() {}

    static BukkitVersion resolve(String serverVersion) {
        if (serverVersion == null) return null;
        // BukkitVersion 0.0.24 has no 26.4 constant. This exact release uses the
        // same public Bukkit PDC and binary item APIs. Do not guess for future releases.
        if (isPaper264(serverVersion)) return BukkitVersion.v26_R5;
        MCVersion minecraftVersion = MCVersion.fromServerVersion(serverVersion);
        return minecraftVersion == null ? null : minecraftVersion.toBukkitVersion();
    }

    static String storageVersion(String serverVersion, BukkitVersion capabilities) {
        return isPaper264(serverVersion) ? "26.4" : capabilities.name();
    }

    private static boolean isPaper264(String serverVersion) {
        return serverVersion != null && serverVersion.endsWith("(MC: 26.4)");
    }
}
