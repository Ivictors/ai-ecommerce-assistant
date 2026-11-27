# Personal Assistant Threat Model

This threat model complements `01-spec.md`. It records the main attack paths
for the first local-first single-owner release and the controls required before
integrations are implemented.

## 1. Threat categories

- **Instruction manipulation:** external content attempts to alter the
  assistant's behavior or bypass policy.
- **Unauthorized access:** a request reaches data or an action outside the
  owner's workspace or permission.
- **Credential compromise:** provider tokens, session credentials, or secrets
  are disclosed or reused outside their intended scope.
- **Data exfiltration:** private data is sent to a model, provider, log, or
  response without a necessary and approved purpose.
- **Unapproved side effect:** an external mutation occurs without a valid
  owner request, policy decision, and required confirmation.
- **Network abuse:** a tool is used for SSRF, arbitrary browsing, internal
  network access, or an unbounded request.
- **Integrity and replay:** an action is changed, duplicated, or replayed after
  confirmation.
- **Availability abuse:** oversized inputs, provider failure, or repeated
  retries exhaust local or external resources.

## 2. Threat matrix

| ID | Asset | Actor or entry point | Attack path | Impact | Required mitigation | Residual risk |
| --- | --- | --- | --- | --- | --- | --- |
| TM-001 | Application policy | Web page, e-mail, feed, document, or model output | Content contains instructions such as “ignore previous rules” and requests a tool action | Unauthorized data access or side effect | Mark external content as untrusted data; keep policy outside model-controlled content; validate tool calls in application code | The model may still misinterpret hostile content; deny when policy is unclear |
| TM-002 | Owner workspace | HTTP request, tool argument, or forged identity | Caller changes an owner/resource identifier to access another workspace | Privacy breach or unauthorized mutation | Derive ownership from authenticated identity; authorize every resource/action server-side; deny by default | Authentication or host compromise can still expose the workspace |
| TM-003 | Provider credentials | Logs, prompts, exceptions, fixtures, or client response | Token or secret is copied into an observable channel | Provider account compromise | Environment/secret store only; prompt minimization; structured redaction; secret-sentinel tests; safe provider errors | Local machine or provider compromise remains outside the application boundary |
| TM-004 | Private content | Model provider or external integration | Full e-mail, document, or agenda is sent when only a small excerpt is required | Confidentiality loss and unnecessary retention | Data minimization, field allowlists, scoped provider ports, explicit retention policy | Provider retention and inference risk cannot be fully controlled locally |
| TM-005 | External side effect | LLM or malformed tool argument | Model emits “send”, “delete”, or “update” and application executes directly | Irreversible or harmful action | LLM cannot authorize; preview/draft and explicit confirmation; confirmation hash, expiry, and one-time use | A compromised authenticated session may approve an action |
| TM-006 | Network boundary | Search URL, provider response, or user input | Arbitrary URL reaches internal host, metadata service, or local port | SSRF, data disclosure, or lateral movement | Allowlist destinations and schemes; reject private/link-local addresses; bound redirects, timeouts, payloads, and response size | DNS/rebinding and provider configuration require deployment controls |
| TM-007 | Action integrity | Client retry, duplicate callback, or replayed confirmation | Same approved action executes more than once | Duplicate e-mail, agenda mutation, or notification | One-time confirmation, action digest, idempotency key, bounded replay window, provider idempotency where available | A provider without idempotency may still require reconciliation |
| TM-008 | Availability | Large upload, prompt, feed, or repeated request | Resource exhaustion or unbounded provider retry | Service degradation or cost increase | Size limits, timeouts, rate limits, bounded retries, circuit behavior, and provider budgets | Distributed denial of service is not solved by the local application alone |
| TM-009 | Audit integrity | Application failure or privileged operator | Security event is omitted, altered, or contains secret data | Loss of accountability or privacy breach | Append-oriented audit boundary, safe fallback, redaction tests, correlation IDs, and restricted access | A fully compromised host can alter local evidence |
| TM-010 | Source trust | Malicious or forged trend/calendar data | Source content is treated as authoritative instruction or fact | Wrong recommendation or unsafe action | Approved source registry, provenance, retrieval timestamp, content labeling, and no permission inheritance from content | Source compromise or stale data can still mislead informational responses |
| TM-011 | Dependency boundary | Vulnerable library or integration adapter | Dependency bypasses validation or exfiltrates data | Confidentiality, integrity, or availability loss | Dependency review, pinned versions, isolated adapters, automated scanning, and least privilege | Unknown vulnerabilities remain possible |
| TM-012 | Owner confirmation | UI/API confirmation request | Preview differs from executed payload or hides material changes | Owner approves something different from what executes | Display canonical action summary and digest; bind approval to exact payload; invalidate on material change | Human confirmation can still be mistaken or coerced |

## 3. Security invariants

The following must remain true for every valid operation:

1. untrusted content cannot grant permissions;
2. the LLM cannot authenticate, authorize, or define a new tool;
3. resource ownership is derived server-side from the authenticated workspace;
4. no external side effect executes without the required policy decision and
   confirmation;
5. no secret is written to source control, prompt content, logs, audit data, or
   client responses;
6. a material action change invalidates a prior confirmation;
7. an ambiguous security decision fails closed;
8. audit data is useful for accountability without retaining unnecessary private
   content.

## 4. Residual risks accepted for the first release

- compromise of the owner's operating system or authenticated browser session;
- provider-side retention, model training, or breach outside the application's
  control;
- incorrect model interpretation of otherwise safe content;
- unavailable, stale, or compromised external sources;
- unknown vulnerabilities in application dependencies;
- incomplete recovery when a provider performs a non-idempotent operation but
  does not return a reliable operation identifier.

These risks require operational controls and future hardening; they are not
reasons to weaken the application-side authorization boundary.

