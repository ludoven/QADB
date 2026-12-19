package com.ludoven.adbtool.agent.artemis

import com.ludoven.adbtool.agent.*
import java.net.URI
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

enum class ProviderType {
    OPENAI_COMPATIBLE,
    GEMINI,
    ANTHROPIC,
    OPEN_ROUTER
}

data class UnifiedModelProfile(
    val provider: ProviderType = ProviderType.OPENAI_COMPATIBLE,
    val baseUrl: String? = null,
    val apiKey: String? = null,
    val model: String = "",
    val vision: Boolean = true,
    val toolCalling: Boolean = true
)

object ArtemisProviderProjection {
    /** The host uses the configured wire protocol, never guesses it from a model name. */
    fun project(provider: ResolvedAgentProvider): Map<String, String> {
        val profile = provider.profile
        validateAgentProviderProfile(profile).getOrThrow()
        validateAgentProviderEndpointSecurity(profile).getOrThrow()
        require(profile.protocol == AgentModelProtocol.OPENAI_COMPATIBLE &&
            profile.authType == AgentProviderAuthType.BEARER && profile.authHeaderName.equals("Authorization", true)) {
            "Artemis currently requires an OpenAI-compatible provider with Bearer authentication"
        }
        require(provider.secretHeaders.isEmpty() && profile.requestOptions.secretHeaderNames.isEmpty() &&
            profile.requestOptions.extraBodyJson.isBlank()) {
            "Artemis cannot apply custom request headers or body options; use the local QADB engine for this provider"
        }
        require(profile.capabilities.text && profile.capabilities.vision && profile.capabilities.toolCalling) {
            "Artemis requires a text, vision and tool-capable provider"
        }
        val key = requireNotNull(provider.authSecret?.trim()?.takeIf(String::isNotEmpty)) { "Provider API key is missing" }
        val endpoint = normalizeChatCompletionsEndpoint(profile.baseUrl)
        require(URI(endpoint).query == null) { "Artemis does not support endpoint query parameters" }
        val node = buildJsonObject {
            put("provider", "openai")
            put("model", provider.model)
            put("fallback", buildJsonObject {
                put("provider", "openai")
                put("model", provider.model)
            })
        }
        return mapOf(
            "OPENAI_API_KEY" to key,
            "OPENAI_BASE_URL" to endpoint.removeSuffix("/chat/completions"),
            "QADB_ARTEMIS_LLM_CONFIG" to buildJsonObject { put("default", node) }.toString()
        )
    }

    fun project(profile: UnifiedModelProfile): Map<String, String> {
        val env = mutableMapOf<String, String>()
        val key = profile.apiKey?.trim().orEmpty()
        if (key.isBlank()) return env

        val base = profile.baseUrl?.trim().orEmpty()
        when (profile.provider) {
            ProviderType.GEMINI -> {
                env["GEMINI_API_KEY"] = key
                env["GOOGLE_API_KEY"] = key
            }
            ProviderType.ANTHROPIC -> {
                env["ANTHROPIC_API_KEY"] = key
                if (base.isNotBlank()) env["ANTHROPIC_BASE_URL"] = base
            }
            ProviderType.OPEN_ROUTER -> {
                env["OPEN_ROUTER_API_KEY"] = key
                env["OPENAI_API_KEY"] = key
                if (base.isNotBlank()) env["OPENAI_BASE_URL"] = base
            }
            ProviderType.OPENAI_COMPATIBLE -> {
                env["OPENAI_API_KEY"] = key
                if (base.isNotBlank()) env["OPENAI_BASE_URL"] = base
            }
        }
        if (profile.model.isNotBlank()) {
            env["ARTEMIS_MODEL"] = profile.model
        }
        return env
    }

    fun inferProviderType(baseUrl: String?, modelName: String): ProviderType {
        val lowerUrl = baseUrl?.lowercase().orEmpty()
        val lowerModel = modelName.lowercase()
        return when {
            "openrouter.ai" in lowerUrl -> ProviderType.OPEN_ROUTER
            "googleapis.com" in lowerUrl || "gemini" in lowerUrl -> ProviderType.GEMINI
            "anthropic.com" in lowerUrl -> ProviderType.ANTHROPIC
            "gemini" in lowerModel -> ProviderType.GEMINI
            "claude" in lowerModel -> ProviderType.ANTHROPIC
            else -> ProviderType.OPENAI_COMPATIBLE
        }
    }
}
