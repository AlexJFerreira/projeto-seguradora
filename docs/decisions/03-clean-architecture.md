# ADR-03 — Aplicação de Clean Architecture

## Contexto

Clean Architecture preconiza que o domínio e os casos de uso sejam independentes de frameworks. Na prática, a aplicação rigorosa desse princípio pode gerar overhead de configuração desproporcional ao benefício, especialmente em serviços de porte reduzido.

## Decisão

Adotou-se uma implementação pragmática de Clean Architecture com a seguinte concessão deliberada:

- Anotações `@Service` do Spring são permitidas nas classes interactor dentro do pacote `core`.

Todas as demais regras de isolamento de camadas são mantidas e verificadas via testes de arquitetura (`CleanArchitectureTest`):

- `core` não possui dependências em `infrastructure`.
- `infrastructure` pode depender de `core`, mas não o contrário.
- Casos de uso comunicam-se com a infraestrutura exclusivamente via interfaces de gateway.
- DTOs de entrada/saída são confinados na camada `infrastructure`.

## Justificativa

A anotação `@Service` não acrescenta lógica ao interactor — serve apenas como marcador para o contêiner de injeção de dependência do Spring. Removê-la exigiria configuração explícita de beans (`@Bean`) em classes de configuração, aumentando o acoplamento com Spring sem ganho real de isolamento: o projeto já depende do Spring Boot como framework de execução.

O objetivo central da Clean Architecture — proteger as regras de negócio de mudanças de framework, banco de dados e mecanismos de entrega — é preservado. A concessão é restrita à notação de ciclo de vida de objetos, não à lógica de domínio.

## Método padrão dos casos de uso

Todas as interfaces de caso de uso expõem um único método nomeado `execute`. A intenção de cada caso de uso é comunicada pelo nome da interface (`CreateInsuranceQuoteUseCase`, `GetInsuranceQuoteUseCase`, etc.), tornando o nome do método redundante e padronizando a assinatura para leitura uniforme no código.

## Estrutura do projeto

```
br.com.alex.project
│
├── core/                                   ← Núcleo independente de framework
│   │
│   ├── domain/                             ← Entidades e objetos de valor
│   │   ├── Customer                        (record — dados do segurado)
│   │   ├── InsuranceQuote                  (record — cotação de entrada)
│   │   ├── InsuranceQuoteEvent             (record — evento publicado na fila)
│   │   ├── InsuranceQuoteResult            (record — cotação persistida)
│   │   ├── MonthlyPremiumAmount            (record — faixa de prêmio mensal)
│   │   ├── Offer                           (record — oferta do serviço externo)
│   │   ├── Product                         (record — produto do serviço externo)
│   │   ├── PolicyIssuedEvent               (record — evento de apólice emitida)
│   │   │
│   │   ├── exception/
│   │   │   └── QuoteValidationException    (exceção de regra de negócio)
│   │   │
│   │   └── validation/                     ← Regras de negócio (Chain of Validators)
│   │       ├── QuoteValidationContext      (agregador de dados para validação)
│   │       ├── QuoteValidator              (classe base abstrata)
│   │       └── validators/
│   │           ├── AssistancesValidator
│   │           ├── CoveragesValidator
│   │           ├── MonthlyPremiumValidator
│   │           ├── OfferActiveValidator
│   │           ├── OfferBelongsToProductValidator
│   │           ├── ProductActiveValidator
│   │           └── TotalCoverageAmountValidator
│   │
│   └── usecase/                            ← Casos de uso
│       ├── gateway/                        ← Interfaces (portas de saída)
│       │   ├── FindInsuranceQuoteGateway
│       │   ├── InsuranceQuoteEventGateway
│       │   ├── OfferGateway
│       │   ├── ProductGateway
│       │   ├── SaveInsuranceQuoteGateway
│       │   └── UpdateInsurancePolicyGateway
│       │
│       ├── factory/                        ← Fábricas de objetos do núcleo
│       │   ├── QuoteValidatorChainFactory      (interface — contrato de montagem da cadeia)
│       │   └── DefaultQuoteValidatorChainFactory (implementação padrão)
│       │
│       └── interactor/                     ← Interfaces + implementações (@Service)
│           ├── CreateInsuranceQuoteUseCase / CreateInsuranceQuoteInteractor
│           ├── GetInsuranceQuoteUseCase    / GetInsuranceQuoteInteractor
│           ├── ProcessPolicyIssuedUseCase  / ProcessPolicyIssuedInteractor
│           └── PublishInsuranceQuoteEventUseCase / PublishInsuranceQuoteEventInteractor
│
└── infrastructure/                         ← Adaptadores e configurações (Spring, MongoDB, ActiveMQ, HTTP)
    │
    ├── web/                                ← Adaptador de entrada: API REST
    │   ├── InsuranceQuoteController
    │   ├── PingController
    │   ├── GlobalExceptionHandler
    │   └── dto/
    │       ├── CustomerRequest / CustomerResponse
    │       ├── InsuranceQuoteRequest / InsuranceQuoteResponse
    │       └── ErrorResponse
    │
    ├── messaging/                          ← Adaptador de entrada/saída: ActiveMQ
    │   ├── PolicyIssuedMessageListener     (consumidor — apólice emitida)
    │   ├── InsuranceQuoteMessageListener   (consumidor — evento de cotação)
    │   └── InsuranceQuoteMessagingGateway  (produtor — implementa InsuranceQuoteEventGateway)
    │
    ├── persistence/                        ← Adaptador de saída: MongoDB
    │   ├── InsuranceQuotePersistenceGateway  (implementa Save/FindInsuranceQuoteGateway)
    │   ├── InsurancePolicyPersistenceGateway (implementa UpdateInsurancePolicyGateway)
    │   ├── InsuranceQuoteRepository          (Spring Data MongoDB)
    │   ├── SequenceGeneratorService          (geração de ID sequencial)
    │   └── document/
    │       ├── InsuranceQuoteDocument
    │       ├── CustomerDocument
    │       └── SequenceDocument
    │
    ├── client/                             ← Adaptador de saída: HTTP (Feign)
    │   ├── ProductClient                   (Feign — implementa ProductGateway)
    │   ├── ProductHttpGateway              (implementa ProductGateway)
    │   ├── OfferClient                     (Feign — implementa OfferGateway)
    │   ├── OfferHttpGateway                (implementa OfferGateway)
    │   └── dto/
    │       ├── ProductResponse
    │       ├── OfferResponse
    │       └── MonthlyPremiumAmountResponse
    │
    └── config/                             ← Configuração de infraestrutura
        ├── ApplicationConfig               (beans de domínio — QuoteValidatorChainFactory)
        ├── CacheConfig                     (Caffeine)
        ├── FeignConfig                     (OpenFeign + Resilience4j)
        ├── JmsConfig                       (ActiveMQ — filas e factories)
        ├── MongoConfig                     (MongoDB — sequência)
        └── OpenApiConfig                   (Springdoc)
```

A fronteira entre `core` e `infrastructure` é atravessada exclusivamente por meio das interfaces de gateway: a implementação concreta (ex.: `InsuranceQuotePersistenceGateway`) fica em `infrastructure` e implementa a interface definida em `core/usecase/gateway`, sem que o domínio conheça a tecnologia de persistência.

## Trade-off: DefaultQuoteValidatorChainFactory no núcleo

A classe `DefaultQuoteValidatorChainFactory` reside em `core/usecase/factory` e nomeia explicitamente todos os validadores que compõem a cadeia. Esse acoplamento foi aceito conscientemente dado o conjunto reduzido e estável de validações da API — adicionar um novo validator exige alteração nessa classe, que pertence ao núcleo.

Uma alternativa seria delegar a composição da cadeia ao Spring: cada `QuoteValidator` seria declarado como `@Bean @Order(N)` em `ApplicationConfig`, e a factory receberia um `List<QuoteValidator>` injetado automaticamente pelo contêiner. Nesse modelo, incluir uma nova validação não tocaria nenhuma classe do `core` — bastaria registrar um novo bean em `infrastructure/config`.

O custo desse modelo é duplo:

- **Acoplamento ao framework no núcleo**: para os beans serem coletados pelo Spring, os validators precisariam de escopo `prototype` (dado que `QuoteValidator.linkWith()` é mutável), introduzindo anotações do Spring (`@Scope`) dentro de `core/domain`.
- **Ordenação implícita**: a sequência da cadeia passaria a depender de `@Order` nos beans, tornando a ordem menos legível do que o encadeamento explícito via `linkWith()`.

O trade-off pode ser revisado em uma evolução futura da API caso o número de validadores cresça a ponto de tornar a manutenção da factory onerosa.

## Consequências

- **Positivas**: simplicidade de configuração, código conciso, compliance verificável automaticamente.
- **Negativas**: presença de anotação de framework no núcleo do domínio (aceita conscientemente).
