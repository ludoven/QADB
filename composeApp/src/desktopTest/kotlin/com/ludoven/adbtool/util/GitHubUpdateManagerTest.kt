package com.ludoven.adbtool.util

import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GitHubUpdateManagerTest {
    private fun assets(vararg names: String) = names.map { GitHubUpdateManager.GitHubAssetResponse(name = it) }

    @Test fun macInstallerMatchesArchitectureRegardlessOfReleaseOrder() {
        val releases = assets("QADB-2.1.2-macos-x64.dmg", "QADB-2.1.2-macos-arm64.dmg")
        assertEquals(releases[1], GitHubUpdateManager.selectInstallerAsset(releases, GitHubUpdateManager.Platform.Mac, "aarch64"))
        assertEquals(releases[0], GitHubUpdateManager.selectInstallerAsset(releases.reversed(), GitHubUpdateManager.Platform.Mac, "x86_64"))
    }

    @Test fun incompatibleBuildDoesNotBecomeAnAutomaticUpdate() {
        assertNull(GitHubUpdateManager.selectInstallerAsset(assets("QADB-linux-x64.deb"), GitHubUpdateManager.Platform.Linux, "arm64"))
        assertNull(GitHubUpdateManager.selectInstallerAsset(assets("QADB-x86.msi"), GitHubUpdateManager.Platform.Windows, "amd64"))
    }

    @Test fun legacyNamesAndWindowsInstallerPreferenceRemainSupported() {
        val releases = assets("QADB-2.1.2.exe", "QADB-2.1.2.msi")
        assertEquals(releases[1], GitHubUpdateManager.selectInstallerAsset(releases, GitHubUpdateManager.Platform.Windows, "amd64"))
    }

    @Test fun explicitArchitectureWinsOverUnlabelledLegacyBuild() {
        val releases = assets("QADB.dmg", "QADB-macos-arm64.dmg")
        assertEquals(releases[1], GitHubUpdateManager.selectInstallerAsset(releases, GitHubUpdateManager.Platform.Mac, "arm64"))
    }

    @Test fun downloadCannotEscapeItsTemporaryDirectory() {
        val directory = Path.of("downloads")
        for (name in listOf("../installer.exe", "..\\installer.exe", "/installer.exe", "C:\\installer.exe", "a:stream", "..", "", "a\n.exe")) {
            assertFailsWith<IllegalArgumentException> { GitHubUpdateManager.installerDownloadPath(directory, name) }
        }
        assertEquals(directory.resolve("QADB-2.1.2.msi"), GitHubUpdateManager.installerDownloadPath(directory, "QADB-2.1.2.msi"))
    }
}
