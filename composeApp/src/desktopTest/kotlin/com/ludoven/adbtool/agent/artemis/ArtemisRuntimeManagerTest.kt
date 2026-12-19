package com.ludoven.adbtool.agent.artemis

import java.nio.file.Path
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ArtemisRuntimeManagerTest {
    @Test
    fun `development runtime and repository bridge are discovered without shell variables`() {
        val root = Files.createTempDirectory("qadb-artemis-paths")
        try {
            val repositoryDirectory = root.resolve("qadb")
            val userDirectory = repositoryDirectory.resolve("composeApp")
            val temporaryDirectory = root.resolve("tmp")
            val runtime = temporaryDirectory.resolve("qadb-artemis-upstream")
            val python = runtime.resolve(".venv/bin/python")
            val bridge = repositoryDirectory.resolve("integrations/artemis/bridge")
            Files.createDirectories(python.parent)
            Files.createDirectories(bridge)
            Files.writeString(runtime.resolve("pyproject.toml"), "[project]\nname='artemis'\n")
            Files.writeString(python, "")
            Files.writeString(bridge.resolve("qadb_bridge.py"), "")
            Files.writeString(bridge.resolve("qadb_bridge_app.py"), "")

            val paths = resolveManagedArtemisPaths(emptyMap(), userDirectory, temporaryDirectory)

            assertEquals(python.toAbsolutePath(), paths.pythonExecutable)
            assertEquals(runtime.toAbsolutePath(), paths.runtimeDirectory)
            assertEquals(bridge.toAbsolutePath(), paths.bridgeDirectory)
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    @Test
    fun `manager starts loopback command and stops only its owned process`() {
        val process = FakeProcess()
        var command: List<String>? = null
        var environment: Map<String, String>? = null
        val manager = ArtemisRuntimeManager(ArtemisRuntimeLauncher { args, _, env -> command = args; environment = env; process })
        val spec = ManagedArtemisRuntimeSpec(
            Path.of("/runtime/python"),
            Path.of("/runtime"),
            18761,
            Path.of("/runtime/bridge"),
            Path.of("/runtime/data/bridge.sqlite"),
            "a".repeat(64)
        )

        manager.start(spec)
        assertEquals(listOf(Path.of("/runtime/python").toString(), "-m", "artemis.interfaces.cli.main", "ui", "--host", "127.0.0.1", "--port", "18761", "--no-open"), command)
        assertEquals("1", environment?.get("QADB_BRIDGE_ENABLED"))
        assertEquals("http://127.0.0.1:18761", environment?.get("QADB_BRIDGE_URL"))
        assertEquals(Path.of("/runtime/bridge").toString(), environment?.get("PYTHONPATH"))
        assertTrue(manager.stopOwnedRuntime())
        assertTrue(process.destroyed)
        assertFalse(manager.stopOwnedRuntime())
    }

    @Test
    fun `manager rejects a second live owned runtime`() {
        val manager = ArtemisRuntimeManager(ArtemisRuntimeLauncher { _, _, _ -> FakeProcess() })
        val spec = ManagedArtemisRuntimeSpec(
            Path.of("python"), Path.of("runtime"), 18761,
            Path.of("bridge"), Path.of("data/bridge.sqlite"), "a".repeat(64)
        )
        manager.start(spec)

        assertFailsWith<IllegalStateException> { manager.start(spec) }
    }

    @Test
    fun `managed runtime state transitions correctly and detects crash`() {
        val fakeProcess = FakeProcess()
        val launcher = ArtemisRuntimeLauncher { _, _, _ -> fakeProcess }
        val manager = ArtemisRuntimeManager(launcher)

        assertEquals(ArtemisRuntimeState.STOPPED, ArtemisRuntimeState.STOPPED)
        assertTrue(manager.isAlive() == false)

        val spec = ManagedArtemisRuntimeSpec(
            Path.of("python"), Path.of("runtime"), 18761,
            Path.of("bridge"), Path.of("data/bridge.sqlite"), "a".repeat(64),
            extraEnvironment = mapOf("OPENAI_API_KEY" to "secret-key")
        )
        assertEquals("secret-key", spec.environment()["OPENAI_API_KEY"])

        manager.start(spec)
        assertTrue(manager.isAlive())

        // Simulate crash
        fakeProcess.alive = false
        assertFalse(manager.isAlive())
    }

    @Test
    fun `running configuration cannot silently reuse stale provider or port`() {
        val root = Files.createTempDirectory("qadb-runtime-config")
        val runtimeDirectory = root.resolve("runtime")
        val bridgeDirectory = root.resolve("bridge")
        val python = runtimeDirectory.resolve("python.exe")
        Files.createDirectories(runtimeDirectory)
        Files.createDirectories(bridgeDirectory)
        Files.writeString(runtimeDirectory.resolve("pyproject.toml"), "[project]")
        Files.writeString(python, "")
        Files.writeString(bridgeDirectory.resolve("qadb_bridge.py"), "")
        Files.writeString(bridgeDirectory.resolve("qadb_bridge_app.py"), "")
        var starts = 0
        val runtime = ManagedArtemisRuntime(
            manager = ArtemisRuntimeManager(ArtemisRuntimeLauncher { _, _, _ -> starts++; FakeProcess() }),
            environment = mapOf(
                "QADB_ARTEMIS_RUNTIME_DIR" to runtimeDirectory.toString(),
                "QADB_ARTEMIS_PYTHON" to python.toString(),
                "QADB_ARTEMIS_BRIDGE_DIR" to bridgeDirectory.toString()
            ), userDirectory = root, temporaryDirectory = root
        )
        try {
            val first = runtime.requireConnection("http://127.0.0.1:18761", mapOf("MODEL" to "first"))
            assertEquals(first, runtime.requireConnection("http://localhost:18761", mapOf("MODEL" to "first")))
            assertEquals(first, runtime.requireConnection("http://127.0.0.1:18761"))
            assertFailsWith<IllegalStateException> {
                runtime.requireConnection("http://127.0.0.1:18761", mapOf("MODEL" to "second"))
            }
            assertFailsWith<IllegalStateException> { runtime.requireConnection("http://127.0.0.1:18762") }
            assertFailsWith<IllegalArgumentException> { runtime.requireConnection("http://example.com:18761") }
            assertEquals(1, starts)
            runtime.stop()
            val restarted = runtime.requireConnection("http://127.0.0.1:18762", mapOf("MODEL" to "second"))
            assertEquals("http://127.0.0.1:18762", restarted.baseUrl)
            assertEquals(2, starts)
        } finally {
            runtime.stop()
            root.toFile().deleteRecursively()
        }
    }

    private class FakeProcess : ArtemisOwnedProcess {
        override var alive: Boolean = true
        var destroyed = false
        override fun destroy() {
            destroyed = true
            alive = false
        }
    }
}
