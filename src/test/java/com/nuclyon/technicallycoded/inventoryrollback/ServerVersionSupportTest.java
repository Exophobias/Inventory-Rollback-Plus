package com.nuclyon.technicallycoded.inventoryrollback;

import com.tcoded.lightlibs.bukkitversion.BukkitVersion;
import com.tcoded.lightlibs.bukkitversion.MCVersion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerVersionSupportTest {

    @Test
    void resolvesRecordedPaper263StartupVersion() {
        BukkitVersion version = ServerVersionSupport.resolve("26.3-32-0c803ba (MC: 26.3)");
        assertEquals(BukkitVersion.v26_R5, version);
        assertEquals(MCVersion.v26_3, version.getMcVersions()[0]);
        // Modern GUI items must take the Bukkit PDC route, never 26.3's obfuscated NMS route.
        assertTrue(version.greaterOrEqThan(MCVersion.v1_20_4.toBukkitVersion()));
    }

    @Test
    void paper264UsesModernCodecsButHasItsOwnStorageMarker() {
        String server = "26.4-58-7996df6 (MC: 26.4)";
        BukkitVersion capabilities = ServerVersionSupport.resolve(server);
        assertEquals(BukkitVersion.v26_R6, capabilities);
        assertEquals(MCVersion.v26_4, capabilities.getMcVersions()[0]);
        assertTrue(capabilities.greaterOrEqThan(MCVersion.v1_20_4.toBukkitVersion()));
        assertEquals("26.4", ServerVersionSupport.storageVersion(capabilities));
        String oldServer = "26.3-273-f9a9898 (MC: 26.3)";
        assertEquals("v26_R5", ServerVersionSupport.storageVersion(ServerVersionSupport.resolve(oldServer)));
    }

    @Test
    void preservesPreviousVersionMapping() {
        assertEquals(BukkitVersion.v26_R4,
                ServerVersionSupport.resolve("26.2-121-deadbee (MC: 26.2)"));
    }

    @Test
    void patchUsesReviewedCapabilitiesAndPreservesInventoryMarkers() {
        var release = ServerVersionSupport.resolve("26.4.1-94-49db02f (MC: 26.4.1)");
        assertEquals(BukkitVersion.v26_R6, release);
        assertEquals("26.4", ServerVersionSupport.storageVersion(release));
    }

    @Test
    void unknownVersionsCannotSelectAnOlderCompatibilityBranch() {
        assertNull(ServerVersionSupport.resolve("26.5-1-deadbee (MC: 26.5)"));
        assertNull(ServerVersionSupport.resolve("26.4.2-1-abcdef0 (MC: 26.4.2)"));
        assertNull(ServerVersionSupport.resolve("26.4.10-1-abcdef0 (MC: 26.4.10)"));
        assertNull(ServerVersionSupport.resolve("26.5-1-abcdef0 (MC: 26.4.1)"));
        assertNull(ServerVersionSupport.resolve(null));
    }
}
