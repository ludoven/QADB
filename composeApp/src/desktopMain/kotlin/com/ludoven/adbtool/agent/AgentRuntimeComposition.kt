package com.ludoven.adbtool.agent

/** QADB's production composition: text advice and visual device execution share one provider store. */
fun createProjectAgentTaskRunner(
    deviceGateway: AgentDeviceGateway,
    providers: AgentProviderRepository = AgentProviderRuntime.repository,
    artemisSettings: ArtemisEnginePreferences = ArtemisEngineRuntime.preferences
): AgentTaskRunner = SelectableAgentTaskRunner(
    artemisSettings = artemisSettings,
    deviceGateway = deviceGateway,
    providerRepository = providers,
    localRunnerFactory = { mode ->
        val role = if (mode == AgentTaskMode.EXECUTE) AgentModelRole.BRAIN else AgentModelRole.RESPONDER
        val snapshot = providers.captureForRun(setOf(role))
        if (mode == AgentTaskMode.EXECUTE) {
            ScreenshotAgentEngine(RoutedScreenshotAgentGateway(snapshot), deviceGateway)
        } else {
            AdvisoryAgentRunner(RoutedAgentModelGateway(snapshot)) { deviceId ->
                deviceGateway.observeLightweight(deviceId, includeUiHierarchy = true)
            }
        }
    }
)
