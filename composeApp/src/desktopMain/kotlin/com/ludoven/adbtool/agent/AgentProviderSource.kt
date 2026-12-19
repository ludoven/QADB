package com.ludoven.adbtool.agent

/** Model routing boundary shared by the persisted repository and a single admitted run. */
interface AgentProviderSource {
    suspend fun ensureMigration()
    suspend fun resolve(role: AgentModelRole): ResolvedAgentProvider?
    fun providerFor(role: AgentModelRole): AgentProviderProfile?
    fun capabilityAttestation(profile: AgentProviderProfile): AgentCapabilityAttestation?
}

/** Process-local credentials and role bindings. Never serialize or log this snapshot. */
class AgentRunProviderSnapshot internal constructor(
    resolved: Map<AgentModelRole, ResolvedAgentProvider>,
    attestations: Map<String, AgentCapabilityAttestation>
) : AgentProviderSource {
    private val providers = resolved.mapValues { (_, provider) -> provider.copy(
        profile = provider.profile.copy(requestOptions = provider.requestOptions.copy(
            secretHeaderNames = provider.requestOptions.secretHeaderNames.toList()
        )),
        secretHeaders = provider.secretHeaders.toMap()
    ) }
    private val capabilities = attestations.toMap()

    override suspend fun ensureMigration() = Unit
    override suspend fun resolve(role: AgentModelRole): ResolvedAgentProvider? = providers[role]
    override fun providerFor(role: AgentModelRole): AgentProviderProfile? = providers[role]?.profile
    override fun capabilityAttestation(profile: AgentProviderProfile): AgentCapabilityAttestation? =
        capabilities[profile.id]?.takeIf { it.isValidFor(profile) }

    override fun toString(): String = "AgentRunProviderSnapshot(roles=${providers.keys}, credentials=<redacted>)"
}
