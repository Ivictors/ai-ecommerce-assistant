# Personal Assistant Product Direction

Status: approved product direction for the first planning cycle. The contract
is the product baseline; individual capabilities remain unimplemented until
their roadmap issues are delivered.

## Product intent

The repository is being repositioned from the legacy e-commerce MVP into a
personal assistant running inside a controlled sandbox for one owner. The
assistant is intended to help with research, planning, English practice, idea
refinement, usage transparency, selected trend monitoring, and email
assistance.

## Product contract

The first product is a local-first, single-owner assistant operating inside a
controlled sandbox. The owner is the only user and the only authority allowed
to approve side effects. A future private deployment may be considered, but a
public multi-user product is outside this contract.

The assistant must classify every capability result as one of these action
levels:

- `INFORMATIONAL`: returns information without changing external state;
- `SUGGESTED`: recommends an action for the owner to evaluate;
- `DRAFT`: prepares content or a change without applying it;
- `AWAITING_CONFIRMATION`: a side effect is ready but blocked until the owner
  explicitly approves it;
- `EXECUTED`: an approved side effect was applied and audited;
- `REJECTED`: the owner or a policy rejected the action;
- `FAILED`: the action could not be completed, with the reason exposed without
  leaking secrets or private content.

Capability boundaries for the first product are:

| Capability | Allowed first behavior | Explicit boundary |
| --- | --- | --- |
| Web research | Search public DuckDuckGo results and return attributed sources | No arbitrary browsing, login, scraping bypass, or external mutation |
| Agenda | Read an approved schedule and suggest or draft changes | Create, update, and delete require owner confirmation |
| English coaching | Converse, correct, explain, and propose exercises | No claim of professional certification or hidden learning memory |
| Idea refinement | Structure, question, compare, and draft ideas | Never execute a business, financial, or operational decision automatically |
| Usage tracking | Report provider usage and clearly label estimates | Never fabricate missing token or cost data |
| Trends | Read owner-selected public feeds or approved APIs | No unofficial X scraping or source registration without approval |
| Email assistance | Read, classify, notify, and draft | Sending, deleting, forwarding, or changing mailbox state requires confirmation |

The first-release success metrics are operational acceptance targets, not
claims that the current implementation already satisfies them:

- every external side effect has an explicit owner confirmation and an audit
  event;
- no secret, access token, password, or unnecessary private content is present
  in logs, telemetry, fixtures, or error responses;
- research results expose a source URL and retrieval time, or explicitly state
  that no source was available;
- usage records distinguish provider-reported values from estimates and never
  invent missing data;
- owner-owned memory and preferences can be inspected and removed;
- unauthorized workspace access is rejected server-side;
- automated tests run without external network access, while live provider
  checks are isolated as smoke tests;
- empty, partial, provider, authorization, and policy failures are distinct to
  the caller.

This issue changes product scope and documentation only. It does not add API
endpoints, database migrations, external credentials, or assistant tools.
Those changes require the subsequent issues and their own acceptance tests.

## Initial capabilities

- DuckDuckGo web search with source attribution;
- agenda and schedule organization;
- English coaching and correction;
- structured idea refinement;
- token and estimated-cost usage reporting;
- monitoring of explicitly selected X and blog sources;
- email reading, prioritization, notifications, drafts, and confirmed sending.

The initial interest map includes studies and projects, entrepreneurship, AI,
communication and charisma, positioning and power, career development,
cybersecurity and authorized penetration testing, relationships, books, and
investments. These are extensible domain modules, not separate assistants or
hardcoded prompt branches.

Each domain may define goals, preferred sources, vocabulary, memory policy,
allowed tools, output style, and safety restrictions. Cross-domain questions
must expose assumptions and remain subject to the common sandbox policy.

## Safety boundary

The assistant is not an authority over external systems. It may suggest or
prepare actions, but side effects require an explicit approval policy. Email
sending, agenda mutation, notifications, source registration, and external
provider access must be auditable, scoped to the owner's workspace, and
revocable.

Web pages, feeds, emails, documents, and model outputs are untrusted input.
They must not grant permissions or override application rules. The detailed
threat model and action policy are maintained in
`.specs/personal-assistant-security/`.

## First-release non-goals

- public multi-user SaaS;
- unrestricted shell, browser, filesystem, calendar, or mailbox access;
- automatic outbound email or calendar mutation without confirmation;
- unofficial X scraping or bypassing access controls;
- autonomous financial, legal, medical, or employment decisions;
- microservices introduced without a demonstrated operational need.

## Migration principle

The existing e-commerce implementation and its contract remain historical
context while the new assistant contract is defined. New behavior must be
specified through the roadmap beginning with issue #68 before production code
is changed. Legacy e-commerce issues were closed as superseded, not marked as
implemented for the personal-assistant product.

## Roadmap

1. Define the product contract and success metrics (#68).
2. Define the sandbox threat model and action policy (#69).
3. Establish the personal workspace and ownership model (#70).
4. Model extensible interest and domain modules (#82).
5. Implement the assistant tools (#71–#77).
6. Build orchestration and approval flow (#78).
7. Build the personal assistant workspace (#79).
8. Evaluate quality, privacy, and reliability (#80).
9. Prepare controlled production delivery (#81).
