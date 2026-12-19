package com.ludoven.adbtool.agent.artemis

import com.ludoven.adbtool.agent.*
import kotlin.test.assertFailsWith
import kotlinx.serialization.json.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArtemisProviderProjectionTest {

    @Test
    fun `inferProviderType recognizes gemini, claude and openrouter endpoints`() {
        assertEquals(
            ProviderType.GEMINI,
            ArtemisProviderProjection.inferProviderType("https://generativelanguage.googleapis.com/v1beta", "gemini-2.5-flash")
        )
        assertEquals(
            ProviderType.ANTHROPIC,
            ArtemisProviderProjection.inferProviderType("https://api.anthropic.com/v1", "claude-3-7-sonnet")
        )
        assertEquals(
            ProviderType.OPEN_ROUTER,
            ArtemisProviderProjection.inferProviderType("https://openrouter.ai/api/v1", "anthropic/claude-3.5-sonnet")
        )
        assertEquals(
            ProviderType.OPENAI_COMPATIBLE,
            ArtemisProviderProjection.inferProviderType("https://api.openai.com/v1", "gpt-4o")
        )
    }

    @Test
    fun `project generates appropriate environment variables for gemini`() {
        val profile = UnifiedModelProfile(
            provider = ProviderType.GEMINI,
            baseUrl = "https://generativelanguage.googleapis.com/v1beta",
            apiKey = "test-gemini-key",
            model = "gemini-2.5-flash"
        )
        val env = ArtemisProviderProjection.project(profile)
        assertEquals("test-gemini-key", env["GEMINI_API_KEY"])
        assertEquals("test-gemini-key", env["GOOGLE_API_KEY"])
        assertEquals("gemini-2.5-flash", env["ARTEMIS_MODEL"])
    }

    @Test
    fun `project generates appropriate environment variables for openrouter`() {
        val profile = UnifiedModelProfile(
            provider = ProviderType.OPEN_ROUTER,
            baseUrl = "https://openrouter.ai/api/v1",
            apiKey = "test-openrouter-key",
            model = "meta-llama/llama-3.1-70b-instruct"
        )
        val env = ArtemisProviderProjection.project(profile)
        assertEquals("test-openrouter-key", env["OPEN_ROUTER_API_KEY"])
        assertEquals("test-openrouter-key", env["OPENAI_API_KEY"])
        assertEquals("https://openrouter.ai/api/v1", env["OPENAI_BASE_URL"])
        assertEquals("meta-llama/llama-3.1-70b-instruct", env["ARTEMIS_MODEL"])
    }

    @Test
    fun `blank api key produces empty environment map`() {
        val profile = UnifiedModelProfile(
            provider = ProviderType.OPENAI_COMPATIBLE,
            baseUrl = "https://api.openai.com/v1",
            apiKey = "",
            model = "gpt-4o"
        )
        val env = ArtemisProviderProjection.project(profile)
        assertTrue(env.isEmpty())
    }
    @Test
    fun `resolved provider uses declared protocol and selected model instead of name heuristics`() {
        val provider = ResolvedAgentProvider(AgentModelRole.BRAIN, AgentProviderProfile(
            id = "proxy", name = "Proxy", baseUrl = "https://proxy.example/v1/chat/completions",
            defaultModel = "claude-via-openai", capabilities = AgentCapabilities(vision = true)
        ), "private-key")
        val env = ArtemisProviderProjection.project(provider)
        assertEquals("https://proxy.example/v1", env["OPENAI_BASE_URL"])
        assertEquals("private-key", env["OPENAI_API_KEY"])
        assertTrue("ANTHROPIC_API_KEY" !in env)
        val model = Json.parseToJsonElement(env.getValue("QADB_ARTEMIS_LLM_CONFIG")).jsonObject.getValue("default").jsonObject
        assertEquals("openai", model.getValue("provider").jsonPrimitive.content)
        assertEquals("claude-via-openai", model.getValue("model").jsonPrimitive.content)
        assertEquals(model.getValue("model"), model.getValue("fallback").jsonObject.getValue("model"))
        assertTrue(!env.getValue("QADB_ARTEMIS_LLM_CONFIG").contains("private-key"))
        assertFailsWith<IllegalArgumentException> {
            ArtemisProviderProjection.project(provider.copy(secretHeaders = mapOf("X-Custom" to "secret")))
        }
        assertFailsWith<IllegalArgumentException> {
            ArtemisProviderProjection.project(provider.copy(profile = provider.profile.copy(authType = AgentProviderAuthType.NONE)))
        }
    }

}
