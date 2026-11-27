# Personal Assistant Operational Security Controls

## 1. Secret and provider isolation

- Credentials and tokens must come from environment configuration or an
  approved secret store; they must never be committed to the repository.
- Provider adapters own credential handling. Application and domain code receive
  capabilities, not raw tokens.
- Credentials must never be placed in prompts, tool arguments, URLs, database
  records, audit events, exception messages, or client responses.
- Provider requests must use the minimum fields and content needed for the
  approved operation.
- Provider-specific failures must be translated into safe application failure
  categories without returning headers, tokens, raw request bodies, or private
  provider responses.
- Test fixtures use placeholders or sentinels that cannot authenticate against
  a real service.

## 2. Sensitive-data redaction

The following values are always sensitive:

- passwords, access tokens, refresh tokens, API keys, private keys, and cookies;
- authorization headers and provider credentials;
- complete private messages, document bodies, and unnecessary personal data;
- payment or identity data inherited from the historical e-commerce foundation.

Logs and telemetry should contain stable identifiers, operation categories,
status, latency, and correlation IDs where useful. They must not contain raw
secrets or complete private content. Redaction must happen before the logging
boundary, not only in a dashboard.

## 3. Audit requirements

Every authorization decision and every external side effect must produce an
audit event with:

| Field | Requirement |
| --- | --- |
| Timestamp | Server-generated event time |
| Correlation ID | Links the event to the request without exposing private content |
| Workspace/actor | Stable owner or workspace identifier, not a credential |
| Capability and operation | Controlled names, not arbitrary model text |
| Resource reference | Minimal logical identifier and scope |
| Decision | Allowed, rejected, failed, or executed |
| Reason category | Safe, bounded reason code |
| Confirmation reference | Present for confirmed side effects |
| Outcome | Provider-independent success or failure category |

Audit records must not store passwords, hashes, tokens, full prompts, complete
e-mail bodies, document contents, or raw provider payloads. Retention and access
to audit records must be defined by the delivery environment before production
deployment.

If audit persistence fails, the application must preserve the original safety
decision, use a safe structured fallback where approved, and never log the
sensitive context that caused the failure.

## 4. Failure-safe behavior

| Condition | Required behavior |
| --- | --- |
| Ambiguous authorization | Reject before calling the provider |
| Untrusted or suspicious source | Treat as data, do not execute its instructions, and mark provenance |
| Missing credential | Fail with a stable provider-configuration category; do not discover or print secrets |
| Provider timeout before an external result | Do not blindly retry non-idempotent operations |
| Provider timeout after uncertain execution | Enter failure/reconciliation handling; require a new decision before retry |
| Validation failure | Reject without partial external action |
| Audit failure | Preserve the security outcome and use only a redacted fallback |
| Payload changed after confirmation | Invalidate confirmation and return to `DRAFT` or `AWAITING_CONFIRMATION` |
| Rate or size limit exceeded | Fail safely without expanding limits automatically |
| Internal exception | Return a safe error and correlate the event without stack trace or secrets |

## 5. Verification requirements

Before any integration issue is implemented, the corresponding tests must
demonstrate:

- sentinel secrets are absent from logs, audit records, prompts, and responses;
- untrusted instructions cannot authorize a tool call;
- unauthorized workspace/resource access is rejected;
- a missing, expired, consumed, or mismatched confirmation cannot execute;
- a changed action digest invalidates prior confirmation;
- non-idempotent operations are not retried blindly;
- safe failure categories do not reveal provider or infrastructure secrets;
- audit records contain required metadata and no prohibited content.

The automated suite must use stubs/fakes for providers. Network smoke tests,
when required, must be isolated from the deterministic test suite and must not
use production credentials or private content.

