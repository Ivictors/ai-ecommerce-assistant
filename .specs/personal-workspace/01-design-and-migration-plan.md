# Personal Workspace and Ownership Model

Status: approved design baseline for issue #70.

This document defines the persistence and ownership boundary for the
personal-assistant direction. It does not add endpoints, migrations, or
runtime behavior. Those changes require a subsequent implementation issue and
acceptance tests.

## 1. Product boundary

The first release uses one local workspace owned by the authenticated
operator. The model must still represent a workspace explicitly so that a
future private deployment can isolate more than one workspace without
rewriting every assistant record.

The workspace is not a tenant-selection feature in the first release. The
server resolves the owner workspace from the authenticated identity; a client
cannot choose an arbitrary workspace identifier.

## 2. Domain concepts

### Workspace

`Workspace` is the aggregate boundary for private assistant data. It has an
internal identifier, an owner identity, lifecycle metadata, and timestamps.

The first release has exactly one active workspace. The invariant is:

```text
active workspace count = 1
active workspace owner = authenticated operator
```

The database must enforce uniqueness for the first-release owner/workspace
relationship. The application must also reject attempts to create a second
active workspace for the same operator.

### Owner

The owner is the existing authenticated user identified by the server-side
principal subject. The client does not provide an authoritative owner id.

The existing `users.id` remains the identity reference during the transition.
It is not replaced by email, display name, or a value supplied in a request.

### Private assistant record

Conversations, notes, agenda items, search history, email metadata, token
usage, owner memory, and preferences are workspace-owned records. Each new
persisted record must carry a non-null `workspace_id` foreign key.

The owner is derived through the workspace relationship. A record must not
use a client-provided `user_id` or `owner_id` as its security boundary.

Provider-specific data, raw email content, and model output remain untrusted
input and must follow the privacy and action policies in the product and
security specifications.

## 3. Access rule

For every private read or mutation:

```text
authenticated principal
  -> resolve owner workspace
  -> query or mutate only records with that workspace_id
```

The application service owns this check. REST resources, AI tools, and the
frontend must not implement or bypass it. A missing or foreign workspace
record is not disclosed to the caller; the API contract must use the approved
private-resource error behavior when those endpoints are implemented.

Persistence tests must prove both directions of the boundary:

1. an owner can access a record in the owner workspace;
2. a principal from another workspace cannot read or mutate it.

## 4. Retention and deletion baseline

The local-first release has no automatic time-based deletion. Data is kept
until the owner explicitly removes it or the local environment is reset.

Owner-controlled deletion is required for private assistant data. Deletion
must be scoped to the resolved workspace and must not affect another
workspace. The implementation issue must define whether each record supports
immediate physical deletion or a short-lived tombstone; that choice is not
introduced by this design-only change.

Workspace deletion is an explicit destructive operation. It requires an
owner-authorized application workflow, a confirmation boundary, an audit
record without private content, and a recoverable backup/export procedure
before physical purge. No cascade-delete migration is authorized by this
issue.

## 5. Persistence model

The future persistence model is:

```text
users (existing authenticated identity)
  1 --- 1 workspace (first release; future 1 --- N)
            1 --- N conversations
            1 --- N notes
            1 --- N agenda_items
            1 --- N search_history
            1 --- N email_metadata
            1 --- N token_usage
            1 --- N memory_and_preferences
```

Every private assistant table must include:

- `workspace_id BIGINT NOT NULL`;
- a foreign key to `workspace`;
- an index beginning with `workspace_id` for owner-scoped access;
- timestamps sufficient for retention and audit workflows.

The exact table names and fields belong to their respective feature issues.
This issue intentionally does not create speculative tables for features that
have not yet been designed.

## 6. Legacy e-commerce data

The existing e-commerce tables are historical foundation data, not personal
assistant records:

- `users`, `products`, `orders`, and `order_items` remain available until a
  separately approved retirement plan exists;
- existing e-commerce rows are not automatically converted into owner
  memories, notes, conversations, or financial records;
- existing `conversations` are legacy records and must not be assigned to a
  workspace implicitly;
- knowledge-document tables remain an existing capability boundary and need a
  separate decision before becoming workspace-owned knowledge;
- no already-applied Flyway migration is rewritten or deleted.

If legacy data is retained during implementation, a preflight check must
report row counts and unmapped records. Any migration that maps or archives
those records requires an explicit rollback plan and a dedicated migration
issue. The safe default is preservation and isolation, not destructive cleanup.

## 7. Migration and rollback strategy

The implementation sequence is deliberately additive:

1. create the `workspace` structure and constraints;
2. bootstrap exactly one workspace for the authenticated operator;
3. add nullable compatibility columns only where a legacy assistant table
   must be transitioned;
4. backfill only records with an approved owner mapping;
5. validate counts, foreign keys, and cross-workspace queries;
6. make `workspace_id` non-null after the backfill gate passes;
7. remove compatibility paths only in a later migration.

Each schema change must be a new Flyway migration. A migration must be
transactional where PostgreSQL supports it, record preflight and postflight
checks, and provide a documented rollback procedure. Rollback means restoring
the database backup and disabling the new application path; down migrations
that destroy ownership data are not part of the first implementation.

## 8. API and security impact

This design does not change an existing endpoint contract. Future private
endpoints must not accept an authoritative workspace or owner id from the
client. If a diagnostic or administrative endpoint exposes workspace
metadata, it must return only the authenticated owner's metadata and must
remain server-authorized.

The workspace boundary applies equally to direct REST calls, AI tool calls,
background processing, and provider callbacks. External content cannot grant
workspace access or change the owner.

## 9. Acceptance traceability

| Issue criterion | Design evidence |
| --- | --- |
| Every personal record has an owner/workspace boundary | Sections 2 and 5 |
| Cross-workspace access is rejected | Section 3 and required tests |
| Retention and deletion are documented | Section 4 |
| Legacy e-commerce treatment is explicit | Section 6 |
| Contracts precede implementation | Sections 7 and 8 |
| Migration and rollback evidence is defined | Section 7 |

## 10. Next implementation slice

The next issue must implement only the workspace aggregate, owner bootstrap,
database migration, and application-level ownership resolver. It must not
implement agenda, email, search, trends, or token-usage features. Those
features add their own workspace-owned tables and tests after this foundation
is available.
