package com.ludoven.adbtool.agent

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.UUID
import java.util.prefs.Preferences
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import kotlin.test.*

class AgentRuntimeCompositionTest {
    @Test
    fun `production ask and plan use injected responder with no device access`() = runBlocking {
        val node = Preferences.userRoot().node("qadb-composition-${UUID.randomUUID()}")
        val requests = mutableListOf<JsonObject>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/v1/chat/completions") { exchange ->
            requests += Json.parseToJsonElement(exchange.requestBody.bufferedReader().use { it.readText() }).jsonObject
            val response = """{"choices":[{"message":{"role":"assistant","content":"Use adb shell pm list packages."}}],"usage":{"prompt_tokens":3,"completion_tokens":2,"total_tokens":5}}""".toByteArray()
            exchange.responseHeaders.set("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        server.start()
        val secrets = object : SecretStore {
            override fun read(account: String): String? = null
            override fun write(account: String, secret: String) = Unit
            override fun delete(account: String) = Unit
        }
        val providers = AgentProviderRepository(node.node("providers"), secrets, AiConfigRepository(node.node("legacy"), secrets))
        val device = object : AgentDeviceGateway {
            override suspend fun isConnected(deviceId: String): Boolean = error("No device access")
            override suspend fun observe(deviceId: String): AgentObservation = error("No device access")
            override suspend fun execute(deviceId: String, action: AgentAction): AgentToolResult = error("No device action")
        }
        try {
            val brain = AgentProviderProfile(id = "brain", name = "Device model", baseUrl = "http://127.0.0.1:${server.address.port}/v1",
                defaultModel = "device-model", authType = AgentProviderAuthType.NONE)
            val response = brain.copy(id = "response", name = "Answer model", defaultModel = "answer-model",
                streamingMode = AgentStreamingMode.DISABLED, capabilities = AgentCapabilities(toolCalling = false),
                limits = AgentProviderLimits(timeoutMs = 2_000, maxRetries = 0))
            providers.upsert(brain, null).getOrThrow()
            providers.upsert(response, null).getOrThrow()
            providers.bind(AgentModelRole.RESPONDER, response.id).getOrThrow()
            val runner = createProjectAgentTaskRunner(device, providers, ArtemisEnginePreferences(node.node("engine")))
            for (mode in listOf(AgentTaskMode.ASK, AgentTaskMode.PLAN)) {
                val result = runner.run("List installed packages", "", AgentTaskUiState(taskMode = mode))
                assertEquals(AgentTaskOutcome.ADVISORY_COMPLETED, result.outcome)
                assertEquals(5, result.usage.totalTokens)
                assertEquals(1, result.messages.size)
                assertTrue(result.messages.single().text.contains("adb shell pm list packages"))
            }
            assertEquals(2, requests.size)
            assertTrue(requests.all { it["model"]?.jsonPrimitive?.content == "answer-model" })
            assertTrue(requests.all { it["tools"] == null })
        } finally {
            server.stop(0)
            node.removeNode()
        }
    }
}
