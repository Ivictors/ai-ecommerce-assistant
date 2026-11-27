# Personal Assistant Action Policy

This policy defines which actions the assistant may perform and how an action
progresses from information to an external side effect. It applies to every
tool, regardless of whether the request originated in the UI, an API client, a
scheduled process, or the LLM.

## 1. Action states

| State | Meaning | External mutation allowed? |
| --- | --- | ---: |
| `INFORMATIONAL` | Returns data or an explanation without changing external state | No |
| `SUGGESTED` | Recommends an action for the owner to evaluate | No |
| `DRAFT` | Prepares content or a proposed change | No |
| `AWAITING_CONFIRMATION` | Canonical action is ready and blocked until the owner confirms | No |
| `EXECUTED` | Approved action was applied and audited | Yes, only for the approved action |
| `REJECTED` | Owner or policy denied the action | No |
| `FAILED` | Action could not complete; reason is safe to expose | No additional mutation |

Valid conceptual transitions are:

```text
INFORMATIONAL -> SUGGESTED -> DRAFT -> AWAITING_CONFIRMATION -> EXECUTED
                                      \-> REJECTED
                                      \-> FAILED
```

An action may move directly from `SUGGESTED` to `REJECTED` or `FAILED`. An
`EXECUTED` action cannot be returned to a pending state. A retry must create a
new action decision and must not reuse an expired or consumed confirmation.

## 2. Authorization rules

1. The application is the only authorization authority.
2. The authenticated identity and workspace are derived server-side.
3. The default decision is deny.
4. Every tool has an explicit capability and operation allowlist.
5. Tool arguments are untrusted and are validated for type, size, scope,
   destination, and ownership.
6. The LLM cannot select a permission, promote an action state, or create a
   tool.
7. External content cannot grant permission or override a user request.
8. A side effect requires a current owner confirmation unless a later approved
   policy explicitly defines a narrower exception.
9. Authorization failure must stop the operation before the provider is called.
10. A provider response cannot expand the original authorization scope.

## 3. Confirmation protocol

An action requiring confirmation must expose a canonical preview containing:

- operation and capability;
- target resource and workspace scope;
- provider or destination;
- material parameters;
- expected effect;
- risk or irreversible behavior;
- expiration time;
- action digest or equivalent immutable identifier.

Confirmation is valid only when:

- it was issued for the authenticated owner;
- it has not expired or been consumed;
- the canonical action digest is unchanged;
- the requested capability and resource are unchanged;
- the confirmation is explicitly accepted by the owner.

Material changes invalidate the confirmation and require a new preview. The
UI is allowed to present the preview, but the backend must enforce every rule.

## 4. Capability matrix

| Capability | Informational | Suggested/draft | Execution policy |
| --- | ---: | ---: | --- |
| DuckDuckGo research | Public results with source and retrieval time | Search refinement | No external mutation; arbitrary browsing is not allowed |
| Agenda | Read approved schedule | Propose or draft an event change | Create, update, and delete require confirmation |
| English coaching | Conversation, correction, explanation | Exercise or study plan | No external mutation |
| Idea refinement | Analysis and structure | Draft plans, alternatives, or questions | No automatic execution of business or personal decisions |
| Token usage | Provider-reported usage and labeled estimates | Budget warning | No billing or provider-plan mutation |
| Trends | Read approved public feeds/APIs | Prioritize or summarize items | No unofficial scraping or source registration without approval |
| E-mail | Read and classify within scope | Notification or draft | Send, delete, forward, archive, or label changes require confirmation |
| Notifications | Read delivery status | Draft notification | Delivery requires confirmation unless a separately approved rule exists |

## 5. Safe denial rules

The action must become `REJECTED` when:

- the authenticated owner or workspace is unavailable;
- ownership cannot be proven;
- the requested operation is not allowlisted;
- the target is outside the workspace or approved provider scope;
- the source or destination is unsafe;
- confirmation is missing, expired, consumed, or mismatched;
- the payload changed materially after confirmation;
- the model asks to bypass a policy or validation rule;
- the application cannot determine whether execution is safe.

The response should provide a stable reason category without exposing tokens,
provider internals, private content, or authorization details that help an
attacker enumerate resources.

## 6. Idempotency and replay

Side-effecting actions must carry an operation identifier. The application must
prevent reuse of a consumed confirmation and must use provider idempotency when
the provider supports it. Non-idempotent operations must not be retried blindly
after an uncertain timeout; they enter `FAILED` or a reconciliation state to be
defined by the integration issue.

## 7. Policy ownership

This policy is enforced by application services and integration ports. REST
resources translate transport data, tools translate model interaction, and
providers perform external calls; none of those adapters may independently
weaken or replace this policy.

