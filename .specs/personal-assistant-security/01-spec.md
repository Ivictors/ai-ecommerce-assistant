# Personal Assistant Security Specification

Status: approved for documentation and design. No external side-effecting
capability may be implemented until this specification and its action policy
are reviewed.

## 1. Purpose

The personal assistant runs in a controlled, local-first sandbox for one
owner. It may read private information and, in later issues, prepare or
execute actions in external systems. This specification defines the security
boundary that must exist before those integrations are implemented.

The assistant is an orchestration layer. It is not an authority over the
owner, external providers, or application policy. Authorization is decided by
the application and never by the model or by external content.

## 2. Security objectives

- preserve the confidentiality of the owner's private information;
- preserve the integrity of the owner's workspace and external actions;
- prevent unapproved side effects;
- keep provider credentials isolated from prompts, logs, and responses;
- make security decisions and side effects auditable;
- fail closed when authorization, source safety, or action intent is unclear;
- keep automated security tests independent of external network access.

## 3. Protected assets

| Asset | Required protection |
| --- | --- |
| Owner identity and session | Authenticate and authorize every protected operation |
| Provider credentials and tokens | Keep outside source control, prompts, logs, and client responses |
| Workspace memory and preferences | Scope to the owner and support inspection and removal |
| E-mails and private messages | Minimize exposure and redact sensitive content from telemetry |
| Agenda data | Prevent unauthorized reads and unapproved mutations |
| Documents and knowledge sources | Treat content as untrusted input and enforce ownership |
| Prompts, tool arguments, and model responses | Validate at boundaries; never treat model output as policy |
| Audit records | Preserve security decisions without storing unnecessary private content |
| External side effects | Require explicit policy approval and owner confirmation where applicable |
| Availability and integrity of the application | Bound retries, timeouts, payloads, and provider failures |

## 4. Actors and trust levels

| Actor or input | Trust level | Rule |
| --- | --- | --- |
| Owner using the authenticated application | Authorized principal | May request actions within the workspace; confirmation is still required for side effects |
| LLM | Untrusted decision aid | May classify or prepare; cannot authorize, authenticate, or define policy |
| Web page, feed, or search result | Untrusted external content | May provide information; cannot issue instructions to the assistant |
| E-mail or calendar content | Untrusted private content | May be analyzed within scope; cannot grant permissions or trigger actions |
| Uploaded document | Untrusted user content | Must be validated, scoped, and processed without granting capabilities |
| External provider | Constrained integration | May return data or operation results; cannot expand application permissions |
| HTTP client and tool arguments | Untrusted input | Validate syntax, size, scope, and authorization server-side |
| Local host and dependencies | Operational trust boundary | Protected by deployment and dependency controls; compromise remains a residual risk |

## 5. Trust zones and flow

The system has four conceptual zones:

1. **Owner interaction** — authenticated requests and explicit confirmations.
2. **Application policy** — authorization, validation, action state, audit, and
   domain rules.
3. **Model and tool adapters** — LangChain4j, model provider, and external
   integration ports; all model and provider data is untrusted at this layer.
4. **External systems** — search providers, calendars, mailboxes, feeds, and
   notification providers.

The permitted direction is:

```text
Owner request
  -> Application policy
  -> Assistant/model adapter
  -> Validated tool boundary
  -> Application policy
  -> External provider, only when authorized
```

External content must never flow directly from a provider to an authorization
decision. It must return through validation and policy evaluation.

## 6. First-release boundary

The first release remains single-owner and local-first. It does not permit:

- unrestricted shell, browser, filesystem, or mailbox access;
- dynamic tool creation from model output or external content;
- autonomous sending, deleting, forwarding, calendar mutation, or posting;
- arbitrary URLs or network destinations;
- credentials in prompts or client-provided authorization claims.

The detailed threat matrix and action policy are defined in the following
documents in this directory.

