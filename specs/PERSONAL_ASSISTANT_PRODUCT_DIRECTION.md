# Personal Assistant Product Direction

Status: proposed direction. The contract is not implementation authority until
issue #68 is approved.

## Product intent

The repository is being repositioned from the legacy e-commerce MVP into a
personal assistant running inside a controlled sandbox for one owner. The
assistant is intended to help with research, planning, English practice, idea
refinement, usage transparency, selected trend monitoring, and email
assistance.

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
They must not grant permissions or override application rules.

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
