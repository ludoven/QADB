# QADB Bridge core

`qadb_bridge.py` is the dependency-free policy/control core for the managed
Artemis runtime. It is not an HTTP server and has no device-action API.
The managed runtime adapter must supply header-based authentication and invoke
`dispatch_allowed` immediately before every final actuator dispatch.

`qadb_bridge_app.py` exposes only the narrow `/qadb/v1/*` control routes, with
OpenAPI and docs disabled. Production must call `create_router()` and mount it
on the already-running Artemis loopback service; `qadb_bridge_server.py` is
only a standalone test adapter and must not be used by the managed runtime.
it refuses to start unless its token and an owned SQLite path arrive as
`QADB_BRIDGE_TOKEN` and `QADB_BRIDGE_LEDGER` in the managed process environment.
The token must not appear in a command line, URL, trace, or normal log.

Implemented invariants:

- random per-instance ownership and constant-time token comparison;
- no cross-instance run control;
- heartbeat expiry activates a stop barrier;
- approvals bind action digest, device and task version, are one-shot and expire;
- the read-only approval snapshot exposes action kind, optional target, digest, device, version and remaining validity; the host rejects manual approval when the target or binding is missing;
- routine interaction kinds (tap, swipe, text input, non-Enter key press, link/app launch) are auto-approved; the worker sends only app-management target names or a fixed Enter label, not coordinates, typed text, or URLs;
- Enter/submit key, app stop, and unknown action kinds remain pending for explicit host confirmation;
- a stop or task-version change clears pending permission; an in-flight dispatch stays tracked until its result is reported;
- optional SQLite ledger transitions are durable control facts only, not proof of a device effect.
- `/stop` reports `quiescent=true` only after the pinned worker reports cleanup completion and no tracked actuator remains in flight. The authenticated `/worker-finished` route cannot by itself claim a device effect.

The worker flow is fail-closed: it registers a run, prepares a canonical action
digest, waits for QADB's one-shot decision, dispatches the same digest, then
records the worker-reported actuator result. `ACTUATOR_OK` means that the
worker reported a successful final dispatch; it is **not** independent proof
that Android reached the intended visible state.

It must not be enabled for write-capable Artemis workers until the pinned
upstream `QadbPolicyActuator` patch is applied and the host supplies an active
heartbeat. The bridge intentionally stops all later dispatches on heartbeat
expiry, task-version changes, stop, missing approval, or action-digest mismatch.

The pinned worker cleanup patch reports `/worker-finished` after background ADB
tasks, tracing, device disconnect, and lock release. If cleanup or an actuator
result is missing, QADB keeps the stop unconfirmed and blocks a new task on the
same device. A restart of the managed runtime loses its in-memory run control;
the desktop does not infer quiescence from an absent run.

## Desktop adapter behavior

- A completed session remains `ENGINE_FINISHED` / `UNVERIFIED` until QADB has
  session-bound verification evidence. A free-form `Checker: verified` summary
  and verification inherited from an earlier task are not such evidence.
- Failed or denied trace actions retain their result and original step identity.
  Missing coordinates or unsupported action kinds never become fabricated taps.
- Missing token totals remain unknown; a total is derived only when both input
  and output counts are provided. Large counters saturate instead of overflowing.
- A live runtime cannot silently reuse a changed provider environment or port.
  Settle/reconcile existing tasks and restart QADB to apply these changes;
  automatic process replacement is not implemented.
- `SqliteBridgeLedger` supports `close()` and context-manager cleanup. Owners
  must close it before removing its database, including in Windows tests.

Local verification without Android SDK helper builds (JDK 17):

```powershell
.\gradlew.bat :composeApp:desktopTest '-Pqadb.includeAndroidHelpers=false' --offline
python -m unittest discover -s integrations/artemis/bridge -p test_qadb_bridge.py
```

For the complete HTTP route suite, use an isolated Python 3.12 environment:

```powershell
python -m venv build/bridge-tests
./build/bridge-tests/Scripts/python.exe -m pip install -r integrations/artemis/requirements-test.txt
./build/bridge-tests/Scripts/python.exe -m unittest discover -s integrations/artemis/bridge -p 'test_*.py'
```

On Unix use `build/bridge-tests/bin/python`. The test lock pins FastAPI and
Starlette to the pinned upstream lock versions so an unrelated global Python
installation cannot break the Bridge HTTP tests. These are test dependencies;
they do not replace the full upstream runtime lock.

These checks do not replace real-device or cross-platform release acceptance.

## QADB Agent composition

The desktop now admits each task through `createProjectAgentTaskRunner`.
`AgentProviderRepository` remains the configuration authority, including the
one-time migration of legacy single-model settings. `AgentProviderSource` lets
model gateways use either that repository or an `AgentRunProviderSnapshot`.
The admission snapshot captures role bindings, credentials, request options and
capability evidence under one repository lock. It is process-local and must
never be serialized. Model or key edits apply to subsequent runs.

| User mode | Model role | Runtime | Device access |
| --- | --- | --- | --- |
| Ask | RESPONDER | AdvisoryAgentRunner | None by default; one authorized read if requested |
| Plan | RESPONDER | AdvisoryAgentRunner | Same read-only policy; no plan execution |
| Execute | BRAIN | ScreenshotAgentEngine + QADB ADB gateway | Existing selected-device binding and action confirmation |
| Execute with experimental Artemis enabled | BRAIN | Managed local Artemis + QADB Bridge | Existing owned-session and policy-gate contract |

The ViewModel owns task state, cancellation, device leases and history; the
composition owns provider and engine admission; model gateways own the wire
protocol; device gateways own Android I/O. Advisory modes share the injected
QADB device gateway, publish answer chunks, and finish as `ADVISORY_COMPLETED`.
They do not claim a verified Android effect, even when authorized evidence was
read. The UI and persisted history label these runs as generated responses.

Artemis projects the resolved BRAIN provider instead of reading old global
single-model settings or inferring a native API from a model name. Patch 0007
loads `QADB_ARTEMIS_LLM_CONFIG` before checkout defaults. Its default and fallback
use the same selected model. Together with patch 0001, this reaches all worker
and utility nodes. The projection currently supports OpenAI-compatible Bearer
providers with text, vision and tools; unsupported custom headers/body options
are rejected with a local-engine suggestion rather than silently dropped.
Readiness and cold-start recovery both use this projection. Recovery of a live
owned runtime can inspect its original connection without changing its models.

Apply and verify the complete seven-patch stack before using an existing
experimental Artemis checkout. `verify_runtime.py` tests worker policy and
managed model expansion without provider or device requests. LF checkout rules
keep manifest checksums stable across platforms. An upstream model contract test
is not a real model/daemon/device acceptance test; packaging remains unvalidated.
