# Personal Assistant Sandbox

Monorepo de e-commerce assistido por IA, construído com Quarkus, Angular,
PostgreSQL, pgvector, LangChain4j e NVIDIA NIM Cloud.

## Current product direction

The repository started as an AI-assisted e-commerce project. Its implemented
e-commerce MVP is now historical foundation code while the product direction
is being remapped to a private assistant for one owner. The target assistant
will support web research, agenda organization, English coaching, idea
refinement, token usage, selected trend monitoring, and email assistance.

The active direction is documented in
[`specs/PERSONAL_ASSISTANT_PRODUCT_DIRECTION.md`](specs/PERSONAL_ASSISTANT_PRODUCT_DIRECTION.md).
The active roadmap includes issues #68 through #82; these capabilities are
planned and are not all implemented yet.

## Por que este projeto existe

O projeto demonstra como integrar um LLM a uma aplicação determinística sem
permitir que o modelo seja a fonte de verdade para preços, estoque,
autorização, pagamentos ou estado dos pedidos.

## O que o projeto é

O projeto oferece inicialização de administrador, cadastro de usuários, hash de senhas com Argon2id,
hashing, RSA-signed JWT access tokens, role-based authorization, conversation
ownership, product and order consultation, structured chat responses, scoped
RAG documents, Angular screens, correlation IDs, health endpoints, Micrometer
metrics, Prometheus/Grafana dashboards, OpenTelemetry/Jaeger tracing, JaCoCo
coverage reporting, CI quality gates, and local container definitions.

Rotação de refresh tokens, recuperação de senha, checkout, pagamentos, estoque avançado,
promoções, devoluções e relatórios ainda não estão implementados.

## Arquitetura

```mermaid
flowchart TD
    U[Angular client] --> R[REST resources]
    R --> A[Application services]
    A --> D[Domain model]
    A --> P[Repository and provider ports]
    P --> DB[(PostgreSQL + pgvector)]
    R --> S[JWT authentication and authorization]
    A --> AI[LangChain4j AI service]
    AI --> T[AI tools]
    T --> A
    AI --> O[NVIDIA NIM Cloud]
```

O fluxo de dependências é `presentation -> application -> domain`.
A infraestrutura implementa as portas de persistência, segurança e integração de IA.
As ferramentas de IA delegam aos serviços de aplicação, sem acessar o banco diretamente.

## Tecnologias

- Java 21 and Quarkus 3.40.1 LTS;
- REST, Jackson, Hibernate ORM/Panache, Bean Validation, and Flyway;
- PostgreSQL 16 with pgvector;
- SmallRye JWT and Argon2id password hashing;
- LangChain4j with NVIDIA NIM Cloud for chat and the existing embedding provider;
- Angular 22, TypeScript 6, RxJS, Vitest, and npm 11.

## Pré-requisitos e configuração segura

- JDK 21;
- Docker Desktop and Docker Compose;
- Node.js compatible with npm 11;
- an NVIDIA API key for live AI flows;
- locally generated RSA keys for JWT signing and verification.

Nunca versione `.env`, credenciais, tokens de acesso, chaves privadas ou chaves de API.
Os valores abaixo são apenas placeholders locais e não devem ser substituídos por segredos reais no README.

Chat uses NVIDIA NIM Cloud through LangChain4j's OpenAI-compatible adapter.
This keeps the application code and `/api/chat` contract provider
agnostic. Embeddings remain unchanged because existing pgvector data uses a
1536-dimensional schema; changing embeddings is a separate future migration.

Crie um arquivo `.env` não versionado na raiz:

```dotenv
POSTGRES_DB=ecommerce
POSTGRES_USER=ecommerce
POSTGRES_PASSWORD=change-me-locally
NVIDIA_API_KEY=set-locally
```

For local JWT signing, provide the RSA key files expected by the backend
(`privateKey.pem` and `publicKey.pem`) or configure
`JWT_PRIVATE_KEY_LOCATION` and `JWT_PUBLIC_KEY_LOCATION`. The container stack
uses `JWT_KEYS_DIR` to mount those files read-only.

## Como executar localmente

Start and stop PostgreSQL with:

```powershell
docker compose up -d
docker compose down
```

Execute o backend no Windows:

```powershell
cd backend/ai-ecommerce-assistant
./mvnw.cmd quarkus:dev
```

The API is available at `http://localhost:8080`. The first administrator is
created through the protected CLI command, not a public HTTP endpoint:

```powershell
./mvnw.cmd quarkus:run
./mvnw.cmd quarkus:run -Dquarkus.args="--test-user"
```

Execute o frontend com:

```powershell
cd frontend/ai-ecommerce-assistant
npm ci
npm start
```

The frontend is available at `http://localhost:4200`.

## Execução com contêineres

The `docker-compose.mvp.yml` stack requires external database credentials,
`NVIDIA_API_KEY`, and `JWT_KEYS_DIR`.

```powershell
cd backend/ai-ecommerce-assistant
./mvnw.cmd package -DskipTests
cd ../..
docker compose -f docker-compose.mvp.yml config
docker compose -f docker-compose.mvp.yml up -d
```

The backend health endpoints are `/q/health/live` and `/q/health/ready`.

## Observabilidade local

The backend exports Micrometer metrics in Prometheus format at
`http://localhost:8080/q/metrics`. Start the local Prometheus and Grafana
stack from the repository root with:

```powershell
docker compose -f docker-compose.observability.yml up -d
```

Prometheus is available at `http://localhost:9090` and Grafana at
`http://localhost:3000` (`admin` / `admin` for this local-only setup). Grafana
provisions the Prometheus datasource and the `AI E-Commerce Overview`
dashboard automatically. The backend must already be running for Prometheus to
scrape it.

The application metrics use bounded tags only: operation names and fixed
outcomes such as `success` or `failure`. They never include emails, tokens,
prompts, document contents, private data, or unbounded identifiers. Tracing
with OpenTelemetry/Jaeger is available as a separate local stack:

```powershell
docker compose -f docker-compose.tracing.yml up -d
```

The Jaeger UI is available at `http://localhost:16686`. The backend sends
OTLP/gRPC traces to `http://localhost:4317` by default; override
`OTEL_EXPORTER_OTLP_TRACES_ENDPOINT` when Jaeger is hosted elsewhere. REST
requests are traced automatically by Quarkus, while chat classification,
NVIDIA calls, and RAG processing receive explicit child spans. The existing
`X-Request-ID` is attached as a bounded correlation attribute. Prompts,
document content, credentials, tokens, emails, and provider keys are never
added to spans. Test execution disables trace export so the automated suite
remains independent of a running Jaeger instance; the local Jaeger stack is
used for development and smoke validation.

## Principais contratos HTTP

| Method | Route | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register a user with a `USER` role |
| `POST` | `/api/auth/login` | Authenticate and obtain an access token |
| `POST` | `/api/products` | Create a product as an administrator |
| `GET` | `/api/products` | List products |
| `GET` | `/api/products/{id}` | Retrieve a product |
| `DELETE` | `/api/products/{id}` | Remove a product as an administrator |
| `GET` | `/api/orders` | List orders owned by the authenticated user |
| `GET` | `/api/orders/{id}` | Retrieve an authorized order |
| `GET/POST` | `/api/conversations` | List or create owned conversations |
| `POST` | `/api/chat?conversationId={id}` | Chat in an owned conversation |
| `POST` | `/api/knowledge-documents` | Upload a document as an administrator |
| `POST` | `/api/knowledge-documents/{id}/process` | Process a document synchronously |
| `POST` | `/api/knowledge-documents/{id}/unpublish` | Unpublish a document |
| `DELETE` | `/api/knowledge-documents/{id}` | Remove an unpublished document |

The detailed contract is maintained in `specs/CONTRACT.md` and the relevant
feature specifications under `.specs/`.

## Status da validação

The latest local validation recorded in the repository is:

- frontend `npm run test:ci`: 51 tests passed in 17 files;
- frontend `npm run coverage`: 51 tests passed; baseline coverage is 90.89%
  statements, 92% branches, 75% functions, and 93.18% lines;
- frontend `npm run typecheck` and `npm run format:check`: passed;
- backend `mvnw.cmd -Pfull-validation verify`: 120 tests passed, 0 failed;
- backend JaCoCo reports are generated during validation and uploaded by CI;
- browser acceptance and live provider validation remain pending in the
  assistant evaluation issue
  [#80](https://github.com/Ivictors/ai-ecommerce-assistant/issues/80);
- the authentication interface is implemented, with manual desktop and mobile
  review retained as historical e-commerce validation; the new personal
  assistant workspace is planned in
  [#79](https://github.com/Ivictors/ai-ecommerce-assistant/issues/79).

The current Maven profile executes database-backed integration tests through
Surefire and intentionally skips Failsafe integration-test execution. Browser
manual acceptance and live assistant quality validation are tracked in issue #80;
test execution separation was implemented in issue #52. OpenTelemetry export
is disabled in the test profile so automated tests do not require Jaeger or
network access.

Quality commands:

```powershell
cd backend/ai-ecommerce-assistant
.\mvnw.cmd verify
.\mvnw.cmd -Pfull-validation verify

cd ../../frontend/ai-ecommerce-assistant
npm run test:ci
npm run coverage
npm run typecheck
npm run format:check
```

Coverage is reported as a quality signal through JaCoCo for the backend and
Vitest coverage for the frontend. It is used to identify critical paths that
need stronger tests; no arbitrary global percentage gate is enforced yet.

Every push to `main` and every pull request targeting `main` runs the GitHub
Actions workflow in `.github/workflows/ci.yml`. It validates Java 21 with the
PostgreSQL/pgvector service, Angular tests and production build, npm audit,
formatting, TypeScript, Docker Compose configuration, and tracked-secret
patterns. Reports are uploaded as workflow artifacts when available. The
workflow does not deploy automatically and uses only CI-local database values;
NVIDIA credentials are not required because the backend tests use provider
placeholders and do not make live model calls.

Run backend tests from `backend/ai-ecommerce-assistant`:

```powershell
# Testes unitários; não exigem PostgreSQL
.\mvnw.cmd test

# Testes de integração com banco; exigem PostgreSQL/pgvector
.\mvnw.cmd -Pintegration-tests test

# Todos os testes Quarkus no perfil de validação baseado em Surefire
.\mvnw.cmd -Pfull-validation verify
```

The default `unit-tests` profile excludes database-backed classes explicitly so
their static test setup cannot open a PostgreSQL connection before JUnit tag
filtering. The `integration-tests` profile includes those classes deliberately.
Failsafe remains reserved for future `@QuarkusIntegrationTest` execution of the
packaged application.

## Fluxo de engenharia

The repository uses a lightweight issue-driven workflow for ongoing work. Each
issue defines its scope and acceptance criteria, changes are
made sequentially on `main`, and each issue receives an individual Conventional
Commit. Existing specifications remain historical project context; new work
does not create additional SLDD artifacts. Do not deploy production from this
workflow.

## Estrutura do repositório

```text
backend/ai-ecommerce-assistant/  Quarkus application
frontend/ai-ecommerce-assistant/ Angular application
specs/                           contracts and development process
.specs/                          feature specifications and evidence
specs/PERSONAL_ASSISTANT_PRODUCT_DIRECTION.md  approved assistant direction
docker-compose.yml               PostgreSQL and pgvector
docker-compose.mvp.yml           local three-service container stack
docker-compose.observability.yml Prometheus and Grafana
docker-compose.tracing.yml       Jaeger and OTLP collector
```

## Estado atual

The e-commerce foundation is suitable for repository-level review and local
demonstration. The personal-assistant product is not production-ready yet.
Product definition, sandbox security, workspace ownership, integrations,
quality evaluation, and controlled delivery remain tracked in issues #68–#82.
