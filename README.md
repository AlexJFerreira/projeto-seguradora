# Insurance Quote API

API REST para criação e consulta de cotações de seguro, com processamento assíncrono de apólices emitidas via mensageria.

---

## Sumário

- [Premissas](#premissas)
- [Como rodar o projeto](#como-rodar-o-projeto)
- [Endereços e interfaces](#endereços-e-interfaces)
- [Mock Server](#mock-server)
- [Collection Postman](#collection-postman)
- [Decisões de projeto](#decisões-de-projeto)

---

## Premissas

As seguintes premissas foram assumidas na ausência de requisitos explícitos:

1. **Campos obrigatórios**: todos os campos necessários para gerar uma cotação são tratados como obrigatórios. Campos opcionais não foram introduzidos sem evidência de necessidade.

2. **Campos do cliente**: o requisito descreve os campos do cliente como livres. Interpretou-se que "livres" se refere ao conteúdo que pode ser preenchido (sem enum restrito, sem validação de CPF/CNPJ, etc.), não à opcionalidade. Os campos foram tratados como obrigatórios pois vinculam a cotação a uma pessoa específica — uma cotação sem identificação do segurado não tem valor operacional.

3. **Cache de produtos e ofertas**: a frequência de atualização de produtos e ofertas é desconhecida, assim como a volumetria de cotações. Adotou-se cache local em memória (Caffeine) com TTL de 1 hora como ponto de partida. A estratégia pode evoluir para TTL maior, cache distribuído ou invalidação por evento conforme métricas do sistema sejam coletadas. Mais detalhes em [ADR-01](docs/decisions/01-cache-strategy.md).

4. **Clean Architecture pragmática**: a arquitetura limpa não precisa ser aplicada em sua forma mais estrita. A única concessão deliberada foi manter anotações `@Service` do Spring nas classes interactor dentro do pacote `core`, exclusivamente para gestão do ciclo de vida pelo contêiner de injeção de dependência. Nenhuma lógica de framework foi introduzida no domínio. Mais detalhes em [ADR-03](docs/decisions/03-clean-architecture.md).

---

## Como rodar o projeto

### Pré-requisitos

- Java 17+
- Docker (ou [Colima](https://github.com/abiosoft/colima) no macOS)

### 1. Subir a infraestrutura local

```bash
docker-compose up -d
```

Sobe MongoDB, ActiveMQ e Mongo Express e Mockoon.

### 2. Executar a aplicação

```bash
./gradlew bootRun
```

A API estará disponível em `http://localhost:8080`.

### 3. Executar os testes

```bash
./gradlew test
```

Executa em sequência:
- Testes unitários
- Testes de contrato (Spring Cloud Contract)
- Testes de integração (TestContainers — requer Docker)
- Testes de arquitetura (ArchUnit)
- Relatório de cobertura JaCoCo (`build/reports/jacoco/test/html/index.html`)

### 4. Executar testes de mutação

```bash
./gradlew pitest
```

Relatório disponível em `build/reports/pitest/index.html`.

---

### 5. Simular emissão de apólice via ActiveMQ

Após criar uma cotação, o sistema aguarda uma mensagem na fila `queue.insurance.policies` informando que a apólice foi emitida. Para simular esse evento manualmente:

1. Acesse o [ActiveMQ Web Console](http://localhost:8161/admin/queues.jsp) com as credenciais `admin / admin`
2. Localize a fila `queue.insurance.policies` e clique em **Send To**
3. Preencha os campos:
   - **Message body** (selecione `Text`):
     ```json
     {
       "policyId": "POL-2024-000001",
       "quoteId": 1,
       "issuedAt": "2024-06-01T13:30:00"
     }
     ```
   - **Number of messages to send**: `1`
4. Clique em **Send**

Após o envio, a aplicação consome a mensagem e atualiza os campos `insurance_policy_id` e `issued_at` da cotação. Verifique via `GET /insurance-quotes/1`.

> **Atenção:** o campo `issuedAt` deve estar no formato `yyyy-MM-dd'T'HH:mm:ss` (sem timezone). Strings com offset como `2024-06-01T13:30:00Z` causarão falha na desserialização e a mensagem será descartada com log de erro.

## Endereços e interfaces

### Infraestrutura local (docker-compose)

| Serviço | Endereço | Credenciais |
|---|---|---|
| MongoDB | `mongodb://localhost:27017` | admin / admin |
| MongoDB Admin (Mongo Express) | http://localhost:8081 | — |
| ActiveMQ Broker | `tcp://localhost:61616` | admin / admin |
| ActiveMQ Web Console | http://localhost:8161/admin/queues.jsp | admin / admin |
| Mockoon (mock do serviço externo) | http://localhost:3000 | — |

### API e documentação

| Recurso | Endereço |
|---|---|
| API base | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI Spec (JSON) | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/ping |

### Relatórios de qualidade (gerados localmente)

| Relatório | Caminho |
|---|---|
| Cobertura de código (JaCoCo) | `build/reports/jacoco/test/html/index.html` |
| Testes de mutação (PITest) | `build/reports/pitest/index.html` |

---

## Mock Server

O projeto utiliza [Mockoon](https://mockoon.com/) como mock do serviço externo de produtos e ofertas. A configuração está em `mockoon/mock-server.json` e é carregada automaticamente pelo container `mockoon` do `docker-compose`, exposto na porta `3000`.

O mock simula dois endpoints:

- `GET http://localhost:3000/products/:id`
- `GET http://localhost:3000/offers/:id`

Qualquer ID não cadastrado retorna `404`.

### Produtos cadastrados

| ID | Nome | Status |
|---|---|---|
| `1b2da7cc-b367-4196-8a78-9cfeec21f587` | Seguro de Vida | Ativo |
| `2c3eb8dd-c478-2307-bcde-af2345678901` | Seguro Residencial | Ativo |
| `3d4fc9ee-d589-3418-cdef-b03456789012` | Seguro Auto | Ativo |
| `b3c4d5e6-f7a8-4b9c-d0e1-f2a3b4c5d6e7` | Seguro Viagem | **Inativo** |

### Ofertas cadastradas

#### Oferta 1 — Seguro de Vida Familiar
- **ID:** `adc56d77-348c-4bf0-908f-22d402ee715c`
- **Produto:** Seguro de Vida (`1b2da7cc`)
- **Status:** Ativo
- **Coberturas:** Incêndio (R$ 500.000), Desastres naturais (R$ 600.000), Responsabilidade civil (R$ 80.000), Roubo (R$ 100.000)
- **Assistências:** Encanador, Eletricista, Chaveiro 24h, Assistência Funerária
- **Prêmio mensal:** R$ 50,00 – R$ 100,74 (sugerido: R$ 60,25)

#### Oferta 2 — Seguro Residencial Essencial
- **ID:** `ddc56d77-348c-4bf0-908f-22d402ee715c`
- **Produto:** Seguro Residencial (`2c3eb8dd`)
- **Status:** Ativo
- **Coberturas:** Incêndio (R$ 400.000), Desastres naturais (R$ 500.000), Responsabilidade civil (R$ 70.000), Roubo (R$ 80.000)
- **Assistências:** Encanador, Eletricista, Chaveiro 24h, Controle de pragas
- **Prêmio mensal:** R$ 45,00 – R$ 95,60 (sugerido: R$ 55,50)

#### Oferta 3 — Seguro Auto Completo
- **ID:** `fdc56d77-348c-4bf0-908f-22d402ee715c`
- **Produto:** Seguro Auto (`3d4fc9ee`)
- **Status:** Ativo
- **Coberturas:** Colisão (R$ 550.000), Desastres naturais (R$ 650.000), Responsabilidade civil (R$ 90.000), Roubo (R$ 110.000)
- **Assistências:** Guincho 24h, Chaveiro 24h, Assistência mecânica, Assistência Funerária
- **Prêmio mensal:** R$ 55,00 – R$ 110,80 (sugerido: R$ 70,00)

#### Oferta 4 — Seguro de Vida Premium *(inativa)*
- **ID:** `c4d5e6f7-a8b9-4c0d-e1f2-a3b4c5d6e7f8`
- **Produto:** Seguro de Vida (`1b2da7cc`)
- **Status:** **Inativo**
- **Coberturas:** Incêndio (R$ 500.000), Desastres naturais (R$ 600.000), Responsabilidade civil (R$ 80.000), Roubo (R$ 100.000)
- **Assistências:** Encanador, Eletricista, Chaveiro 24h, Assistência Funerária
- **Prêmio mensal:** R$ 60,00 – R$ 120,00 (sugerido: R$ 80,00)

### IDs válidos sem resposta de oferta (→ 404)

Os produtos listam algumas ofertas nos seus arrays `offers` que não possuem resposta cadastrada no mock — qualquer requisição a esses IDs retorna 404. Isso permite testar os cenários de "oferta não encontrada" sem precisar de IDs completamente aleatórios.

| ID da oferta | Listado no produto |
|---|---|
| `bdc56d77-348c-4bf0-908f-22d402ee715c` | Seguro de Vida (`1b2da7cc`) |
| `cdc56d77-348c-4bf0-908f-22d402ee715c` | Seguro de Vida (`1b2da7cc`) |
| `edc56d77-348c-4bf0-908f-22d402ee715c` | Seguro Residencial (`2c3eb8dd`) |
| `3b9f84af-7dc3-42f1-b8e5-b1732f1592e7` | Seguro Auto (`3d4fc9ee`) |

---

## Collection Postman

O arquivo `insurance-quote-api.postman_collection.json` na raiz do projeto contém todas as requisições da API e dos serviços externos, organizadas em pastas por finalidade.

### Como importar

1. Abra o Postman e clique em **Import**
2. Selecione o arquivo `insurance-quote-api.postman_collection.json`
3. A collection já vem com duas variáveis de ambiente configuradas:
   - `base_url` → `http://localhost:8080` (API principal)
   - `mock_url` → `http://localhost:3000` (Mockoon)

### Estrutura da collection

```
Insurance Quote API
├── Health
│   └── Ping                                   GET  /ping
│
├── Insurance Quotes
│   ├── Create Quote — 201 Created             (3 requisições — happy path por produto/oferta)
│   ├── Validação de Campos — 400              (13 requisições — campos inválidos ou ausentes)
│   ├── Regras de Negócio — 422                (8 requisições — violações de regra de negócio)
│   ├── Get Quote                              (3 requisições — busca por ID existente e não encontrado)
│   └── Publish Event                          (1 requisição — publicação manual de evento na fila)
│
└── External Services
    ├── Products                               (4 requisições — 3 produtos cadastrados + 1 não encontrado)
    └── Offers                                 (4 requisições — 3 ofertas cadastradas + 1 não encontrada)
```

### Pasta: Validação de Campos (400)

Cobre todas as regras de validação de entrada (`@Valid`). Cada requisição envia exatamente um campo inválido ou ausente para isolar o erro retornado:

| Cenário | Campo |
|---|---|
| product_id ausente | `product_id` |
| product_id formato inválido | `product_id` |
| offer_id ausente | `offer_id` |
| offer_id formato inválido | `offer_id` |
| category ausente | `category` |
| total_monthly_premium_amount ausente | `total_monthly_premium_amount` |
| total_monthly_premium_amount negativo | `total_monthly_premium_amount` |
| total_coverage_amount ausente | `total_coverage_amount` |
| coverages ausente | `coverages` |
| assistances ausente | `assistances` |
| customer ausente | `customer` |
| customer.document_number ausente | `customer.document_number` |
| customer.email formato inválido | `customer.email` |

### Pasta: Regras de Negócio (422)

Cobre violações de regras de domínio validadas após busca nos serviços externos. Os cenários seguem a ordem da cadeia de validação e usam IDs reais do mock para garantir que a falha ocorre na regra correta:

| Cenário |
|---|
| Produto não encontrado |
| Produto inativo |
| Oferta não encontrada |
| Oferta inativa |
| Oferta não pertence ao produto |
| Cobertura não disponível na oferta |
| Assistência não disponível na oferta |
| Prêmio mensal abaixo do mínimo |
| Prêmio mensal acima do máximo |
| Total de cobertura diverge da soma |

---

## Decisões de projeto

As decisões de design e arquitetura relevantes estão documentadas como Architecture Decision Records (ADRs):

| # | Decisão | Descrição resumida |
|---|---|---|
| [ADR-01](docs/decisions/01-cache-strategy.md) | Estratégia de cache | Cache local Caffeine com TTL de 1h para produtos e ofertas |
| [ADR-02](docs/decisions/02-validation-architecture.md) | Arquitetura de validação | Chain of Validators com `QuoteValidationContext` compartilhado |
| [ADR-03](docs/decisions/03-clean-architecture.md) | Aplicação de Clean Architecture | Pragmatismo com `@Service` no core; isolamento verificado via ArchUnit |
| [ADR-04](docs/decisions/04-resilience-pattern.md) | Padrão de resiliência | Circuit Breaker + Retry via Resilience4j para clientes HTTP externos |
| [ADR-05](docs/decisions/05-testing-strategy.md) | Estratégia de testes | Pirâmide: unitários, contratos, integração (TestContainers), mutação (PITest) |
| [ADR-06](docs/decisions/06-status-codes.md) | Convenção de status codes | 400 para erros de entrada, 422 para regras de negócio; 503 para circuit breaker |
