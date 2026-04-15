# ADR-04 — Padrão de Resiliência para Clientes HTTP Externos

## Contexto

A criação de uma cotação depende de chamadas HTTP a um serviço externo de produtos e ofertas. Falhas ou lentidão nesse serviço podem propagar-se para a API de cotações, degradando sua disponibilidade.

## Decisão

Adotou-se a combinação de **Circuit Breaker + Retry** via Resilience4j integrado ao Spring Cloud OpenFeign para os clientes `ProductClient` e `OfferClient`.

### Configuração do Circuit Breaker

| Parâmetro | Valor | Racional |
|---|---|---|
| Tipo de janela | `COUNT_BASED` | Determinismo em testes e ambientes com baixo throughput |
| Tamanho da janela | 10 requisições | Amostra mínima para decisão estatística |
| Limiar de falhas | 50% | Equilíbrio entre sensibilidade e tolerância a falhas esporádicas |
| Limiar de lentidão | 80% de requisições > 3s | Protege contra degradação silenciosa |
| Tempo em aberto | 15s | Permite recuperação rápida sem janela desnecessariamente longa |
| Chamadas em semi-aberto | 3 | Sondagem conservadora antes de fechar o circuito |

### Configuração de Retry

| Parâmetro | Valor | Racional |
|---|---|---|
| Tentativas máximas | 3 | Uma tentativa original + 2 retentativas |
| Espera inicial | 500ms | Backoff exponencial: 500ms → 1s → 2s |
| Multiplicador exponencial | 2x | Reduz pressão sobre serviço em recuperação |
| Exceções retentáveis | `IOException`, `RetryableException` | Falhas de rede e timeouts — erros recuperáveis |
| Exceções ignoradas | `CallNotPermittedException` | Circuito aberto não deve ser retentado |

## Consequências

- **Positivas**: falhas no serviço externo não cascadeiam para os consumidores da API de cotações; retries cobrem instabilidades transitórias de rede.
- **Negativas**: em pior caso, uma requisição pode levar até ~3,5s antes de falhar definitivamente (3 tentativas com backoff exponencial); os valores de configuração são pontos de partida e devem ser calibrados com base em dados de produção.
