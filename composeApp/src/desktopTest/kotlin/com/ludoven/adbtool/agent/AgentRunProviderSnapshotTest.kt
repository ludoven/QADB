package com.ludoven.adbtool.agent

import java.util.UUID
import java.util.prefs.Preferences
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class AgentRunProviderSnapshotTest {
    @Test
    fun `admitted run keeps role binding credentials and capability evidence after settings change`() = runBlocking {
        val node = Preferences.userRoot().node("qadb-run-snapshot-${UUID.randomUUID()}")
        val secrets = TestSecrets()
        val repo = AgentProviderRepository(node, secrets, AiConfigRepository(node.node("legacy"), secrets),
            AgentCapabilityAttestationStore(node.node("capabilities")))
        val first = AgentProviderProfile(id = "first", name = "First", baseUrl = "https://example.com/v1",
            defaultModel = "model-one", capabilities = AgentCapabilities(vision = true))
        val second = first.copy(id = "second", name = "Second", defaultModel = "model-two")
        try {
            repo.upsert(first, "first-secret").getOrThrow()
            repo.attestCapabilities(first, AgentCapabilityTier.L3_VISUAL_AGENT)
            val admitted = repo.captureForRun(setOf(AgentModelRole.BRAIN, AgentModelRole.RESPONDER))
            repo.upsert(first.copy(defaultModel = "edited-model"), "edited-secret").getOrThrow()
            repo.upsert(second, "second-secret").getOrThrow()
            repo.bind(AgentModelRole.BRAIN, second.id).getOrThrow()
            assertEquals("model-one", admitted.resolve(AgentModelRole.BRAIN)?.model)
            assertEquals("first-secret", admitted.resolve(AgentModelRole.BRAIN)?.authSecret)
            assertEquals("model-one", admitted.providerFor(AgentModelRole.RESPONDER)?.defaultModel)
            assertEquals(AgentCapabilityTier.L3_VISUAL_AGENT, admitted.capabilityAttestation(first)?.tier)
            val next = repo.captureForRun(setOf(AgentModelRole.BRAIN))
            assertEquals("model-two", next.resolve(AgentModelRole.BRAIN)?.model)
            assertEquals("second-secret", next.resolve(AgentModelRole.BRAIN)?.authSecret)
            assertNull(next.resolve(AgentModelRole.RESPONDER))
            assertFalse(admitted.toString().contains("first-secret"))
        } finally { node.removeNode() }
    }

    @Test
    fun `text run snapshot does not load unrelated device provider credentials`() = runBlocking {
        val node = Preferences.userRoot().node("qadb-text-snapshot-${UUID.randomUUID()}")
        val secrets = TestSecrets()
        val repo = AgentProviderRepository(node, secrets, AiConfigRepository(node.node("legacy"), secrets))
        try {
            val brain = AgentProviderProfile(id = "brain", name = "Brain", baseUrl = "https://example.com/v1", defaultModel = "visual")
            val text = brain.copy(id = "text", name = "Text", defaultModel = "text", authType = AgentProviderAuthType.NONE)
            repo.upsert(brain, "visual-key").getOrThrow()
            repo.upsert(text, null).getOrThrow()
            repo.bind(AgentModelRole.RESPONDER, text.id).getOrThrow()
            secrets.failReads = true
            val snapshot = repo.captureForRun(setOf(AgentModelRole.RESPONDER))
            assertEquals("text", snapshot.resolve(AgentModelRole.RESPONDER)?.model)
            assertNull(snapshot.resolve(AgentModelRole.BRAIN))
        } finally { node.removeNode() }
    }

    private class TestSecrets : SecretStore {
        private val values = mutableMapOf<String, String>()
        var failReads = false
        override fun read(account: String): String? {
            if (failReads && values.containsKey(account)) error("Unrelated provider credentials must not be read")
            return values[account]
        }
        override fun write(account: String, secret: String) { values[account] = secret }
        override fun delete(account: String) { values.remove(account) }
    }
}
