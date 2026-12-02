# Personal Assistant Sandbox

Sandbox de um assistente pessoal orientado por IA, executado inicialmente de
forma local e destinado a um único proprietário. O projeto usa Quarkus,
Angular, PostgreSQL/pgvector, LangChain4j e NVIDIA NIM Cloud.

## Direção atual

O repositório começou como um e-commerce assistido por IA. O e-commerce
continua disponível como fundação histórica e código de referência, mas não é
mais o produto-alvo.

O objetivo atual é construir um assistente pessoal para ajudar o proprietário
com estudos e projetos, empreendedorismo, carreira, IA, comunicação, carisma,
posicionamento, cibersegurança autorizada, relacionamentos, livros,
investimentos, pesquisa na web, agenda, inglês, refinamento de ideias, uso de
tokens, tendências e e-mails. A direção é inspirada em agentes pessoais como
[Hermes Agent](https://github.com/NousResearch/hermes-agent) e
[Qlawkus](https://github.com/omatheusmesmo/Qlawkus), mas este projeto possui
um escopo e uma arquitetura próprios.

As capacidades são desenvolvidas por issues. A base de workspace, ownership,
pesquisa web, agenda e coaching de inglês já foi implementada. A próxima
entrega é o workspace de refinamento de ideias (#74), seguido por métricas de
uso, tendências, e-mail, orquestração, frontend dedicado, avaliação e
preparação para uma futura entrega controlada.

O contrato do produto está em
[`specs/PERSONAL_ASSISTANT_PRODUCT_DIRECTION.md`](specs/PERSONAL_ASSISTANT_PRODUCT_DIRECTION.md).
O modelo de ameaças e a política de ações estão em
[`.specs/personal-assistant-security/`](.specs/personal-assistant-security/).

## Princípios

- primeira versão local-first e single-owner;
- autorização decidida pelo backend, nunca pelo LLM;
- páginas, e-mails, feeds, documentos e respostas do modelo são entradas não
  confiáveis;
- efeitos externos exigem autorização e, quando aplicável, confirmação
  explícita do proprietário;
- credenciais, tokens e dados privados não entram em prompts, logs ou respostas;
- ferramentas de IA delegam para serviços de aplicação e não acessam o banco
  diretamente;
- testes automatizados não dependem de rede ou credenciais reais;
- cada mudança relevante é trabalhada por issue e commit Conventional Commit.

## O que já existe

A fundação atual contém autenticação com Argon2id, JWT RSA, autorização por
papéis, ownership de conversas e pedidos, catálogo, consulta de pedidos,
respostas estruturadas no chat, documentos RAG com escopos, integração
LangChain4j com NVIDIA NIM Cloud, frontend Angular legado, IDs de correlação,
health checks, métricas Micrometer, dashboards Prometheus/Grafana, tracing
opcional com OpenTelemetry/Jaeger, cobertura JaCoCo/Vitest, CI e ambientes
locais com Docker Compose.

Além da base técnica, as seguintes capacidades do assistente já estão
disponíveis: pesquisa web pública com atribuição de fonte, agenda com rascunho
e confirmação, e coaching de inglês com modos estruturados. O refinamento de
ideias e as demais capacidades da direção do produto ainda são entregues
incrementalmente pelas issues abertas.

## Referências e posicionamento

Hermes Agent demonstra um runtime amplo, com CLI, múltiplos canais,
ferramentas, memória, skills e automações. Qlawkus explora uma abordagem
Quarkus/LangChain4j para um agente pessoal single-user, com memória, skills,
mensageria e capacidades compostas. Este repositório não tenta reproduzir
esses produtos: ele usa as ideias como referência para construir um sandbox
menor, explicável e orientado ao proprietário, com confirmação explícita para
efeitos colaterais e regras determinísticas no backend.

## Arquitetura

```mermaid
flowchart TD
    U[Proprietário] --> F[Frontend Angular]
    F --> R[Recursos REST]
    R --> A[Serviços de aplicação]
    A --> D[Domínio]
    A --> P[Portas de persistência e provedores]
    P --> DB[(PostgreSQL + pgvector)]
    A --> AI[Serviço LangChain4j]
    AI --> T[Ferramentas controladas]
    T --> A
    AI --> N[NVIDIA NIM Cloud]
```

O fluxo preferencial é `apresentação -> aplicação -> domínio`. A infraestrutura
implementa as portas de persistência e integração. O LLM é um componente de
apoio e não é fonte de verdade para autorização, ownership, preços, estoque,
pedidos ou efeitos externos.

## Tecnologias

- Java 21 e Quarkus 3.40.1 LTS;
- REST, Jackson, Hibernate ORM/Panache, Bean Validation e Flyway;
- PostgreSQL 16 com pgvector;
- SmallRye JWT e Argon2id;
- LangChain4j com NVIDIA NIM Cloud;
- Angular 22, TypeScript 6, RxJS, Vitest e npm 11;
- Micrometer, Prometheus, Grafana, OpenTelemetry e Jaeger;
- JaCoCo para cobertura do backend.

## Pré-requisitos e configuração segura

- JDK 21;
- Docker Desktop e Docker Compose;
- Node.js compatível com npm 11;
- chave da NVIDIA somente para fluxos reais de IA;
- chaves RSA locais para assinatura e validação dos JWTs.

Nunca versione `.env`, senhas, tokens, chaves privadas, certificados ou chaves
de API. Os valores abaixo são apenas placeholders locais:

```dotenv
POSTGRES_DB=ecommerce
POSTGRES_USER=ecommerce
POSTGRES_PASSWORD=change-me-locally
NVIDIA_API_KEY=set-locally
```

Crie `.env` na raiz sem adicioná-lo ao Git. Para o JWT, forneça `privateKey.pem`
e `publicKey.pem` ou configure `JWT_PRIVATE_KEY_LOCATION`,
`JWT_PUBLIC_KEY_LOCATION` e `JWT_KEYS_DIR` conforme o ambiente.

## Execução local

```powershell
docker compose up -d
```

Backend:

```powershell
cd backend/ai-ecommerce-assistant
.\mvnw.cmd quarkus:dev
```

Frontend:

```powershell
cd frontend/ai-ecommerce-assistant
npm ci
npm start
```

O backend ficará em `http://localhost:8080` e o frontend em
`http://localhost:4200`. Para encerrar os serviços locais:

```powershell
docker compose down
```

## Containers e observabilidade

```powershell
cd backend/ai-ecommerce-assistant
.\mvnw.cmd package -DskipTests
cd ../..
docker compose -f docker-compose.mvp.yml config
docker compose -f docker-compose.mvp.yml up -d
```

Health checks: `/q/health/live` e `/q/health/ready`.

Para métricas locais:

```powershell
docker compose -f docker-compose.observability.yml up -d
```

Prometheus fica em `http://localhost:9090`, Grafana em
`http://localhost:3000` e as métricas do backend em
`http://localhost:8080/q/metrics`.

Para tracing opcional:

```powershell
docker compose -f docker-compose.tracing.yml up -d
```

O Jaeger fica em `http://localhost:16686`. Prompts, documentos, credenciais,
tokens, e-mails e dados privados não devem ser enviados para logs ou spans.

## Contratos HTTP existentes

Estas rotas pertencem principalmente à fundação e-commerce e à infraestrutura
atual. Novas capacidades do assistente receberão contratos próprios após as
issues correspondentes:

| Método | Rota | Função |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Cadastrar usuário com papel `USER` |
| `POST` | `/api/auth/login` | Autenticar e obter token |
| `POST` | `/api/products` | Criar produto como administrador |
| `GET` | `/api/products` | Listar produtos |
| `GET` | `/api/products/{id}` | Consultar produto |
| `DELETE` | `/api/products/{id}` | Remover produto como administrador |
| `GET` | `/api/orders` | Listar pedidos autorizados |
| `GET` | `/api/orders/{id}` | Consultar pedido autorizado |
| `GET/POST` | `/api/conversations` | Listar ou criar conversas próprias |
| `POST` | `/api/chat?conversationId={id}` | Conversar em conversa própria |
| `POST` | `/api/knowledge-documents` | Enviar documento como administrador |
| `POST` | `/api/knowledge-documents/{id}/process` | Processar documento |
| `POST` | `/api/knowledge-documents/{id}/unpublish` | Despublicar documento |
| `DELETE` | `/api/knowledge-documents/{id}` | Remover documento despublicado |

Os contratos detalhados estão em `specs/CONTRACT.md` e nos documentos de
feature dentro de `.specs/`.

## Testes e validação

Backend:

```powershell
cd backend/ai-ecommerce-assistant
.\mvnw.cmd test
.\mvnw.cmd -Pintegration-tests test
.\mvnw.cmd -Pfull-validation verify
```

Frontend:

```powershell
cd frontend/ai-ecommerce-assistant
npm run test:ci
npm run coverage
npm run typecheck
npm run format:check
```

Os testes devem permanecer independentes de rede e credenciais reais. Smoke
tests de provedores externos devem ser executados separadamente.

## Fluxo de engenharia

1. definir objetivo e critérios de aceite;
2. revisar requisitos, riscos e limites;
3. implementar uma issue por vez na branch `main`;
4. criar commits individuais com Conventional Commits;
5. executar testes e validações adequados;
6. fazer code review antes do push;
7. atualizar a documentação quando o comportamento mudar.

Não são abertas branches ou pull requests neste fluxo pessoal. A produção não
deve ser utilizada como destino direto do ambiente de desenvolvimento.

## Estrutura do repositório

```text
backend/ai-ecommerce-assistant/  Aplicação Quarkus
frontend/ai-ecommerce-assistant/ Aplicação Angular
specs/                           Contratos e processo de desenvolvimento
.specs/                          Especificações e evidências das features
docker-compose.yml               PostgreSQL e pgvector
docker-compose.mvp.yml           Stack local da aplicação
docker-compose.observability.yml Prometheus e Grafana
docker-compose.tracing.yml       OpenTelemetry e Jaeger
```

## Estado atual

O produto está na fase de construção do sandbox do assistente pessoal. O
contrato do produto e a política de segurança foram documentados nas issues
#68 e #69. As entregas seguintes são refinamento de ideias, módulos de
interesses, rastreamento de uso, tendências, e-mail, ferramentas controladas,
orquestração, frontend do assistente, avaliação e preparação para uma futura
entrega controlada.

O projeto ainda não é um produto de produção para usuários externos.
