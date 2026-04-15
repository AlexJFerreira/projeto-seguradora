# ADR-06 — Convenção de Status Codes HTTP

## Contexto

Em APIs REST, a escolha de status codes impacta diretamente a usabilidade para quem consome a API. A principal ambiguidade do projeto estava em distinguir erros de **validação de entrada** (campo faltando, formato inválido) de erros de **regra de negócio** (produto inativo, oferta não pertence ao produto), que poderiam razoavelmente receber 400 ou 422.

## Decisão

| Status | Situação | Exceção mapeada |
|---|---|---|
| `200 OK` | Recurso encontrado / operação bem-sucedida | — |
| `201 Created` | Cotação criada com sucesso | — |
| `202 Accepted` | Evento aceito para processamento assíncrono | — |
| `400 Bad Request` | Campos obrigatórios ausentes, formato inválido, valor fora de domínio (`@Valid`, `@Positive`) | `MethodArgumentNotValidException`, `ConstraintViolationException` |
| `404 Not Found` | Cotação não encontrada pelo ID informado | `Optional.empty()` no controller |
| `422 Unprocessable Entity` | Regra de negócio violada (produto/oferta inativo, oferta não pertence ao produto, coberturas/assistências inválidas, prêmio fora do intervalo) | `QuoteValidationException` |
| `422 Unprocessable Entity` | Produto ou oferta referenciado não existe no serviço externo | `FeignException.NotFound` |
| `503 Service Unavailable` | Circuit breaker aberto — serviço externo temporariamente indisponível | `CallNotPermittedException` |

## Justificativa

### 400 vs 422

A distinção central do projeto:

- **400** é reservado para erros em que a requisição é sintaticamente inválida ou estruturalmente incompleta — campo `@NotNull` ausente, UUID malformado, valor negativo onde se espera positivo. O servidor sequer precisa consultar regras de domínio para rejeitar.
- **422** é usado quando a requisição é sintaticamente correta, mas semanticamente não pode ser processada. A RFC 9110 define o código como *"the server understands the content type and syntax, but was unable to process the contained instructions"*. Isso descreve exatamente as violações de regra de negócio do projeto: a cotação está bem formada, mas referencia um produto inativo ou uma oferta de outro produto.

Usar 400 para ambos os casos prejudica o consumidor da API, que não consegue distinguir se precisa corrigir o formato do payload ou a lógica de montagem da cotação.

### FeignException.NotFound → 422 (não 404)

Quando o serviço externo retorna 404 para um produto ou oferta, o significado semântico para o cliente desta API é: *"o ID que você informou não corresponde a um recurso válido"*. Isso é uma violação de semântica da requisição (422), não uma indicação de que o endpoint desta API não foi encontrado (404). Propagar o 404 externo confundiria o cliente sobre qual recurso não foi localizado.

### 201 para criação

O `POST /insurance-quotes` retorna `201 Created` em vez de `200 OK` para sinalizar explicitamente que um novo recurso foi persistido. O endpoint não retorna o recurso criado no corpo (apenas o status), o que é um padrão aceitável quando o cliente pode obtê-lo via `GET`.

### 202 para eventos

O `POST /insurance-quotes/events` publica uma mensagem em fila e retorna imediatamente sem aguardar processamento. O `202 Accepted` indica que a requisição foi recebida e será processada de forma assíncrona — diferente de `200`, que implicaria processamento síncrono concluído.

### 503 para circuit breaker

Quando o circuit breaker está aberto, o serviço externo está indisponível. O `503 Service Unavailable` comunica ao cliente que o problema é temporário e do lado do servidor, não um erro na requisição. Retornar 422 nesse cenário seria incorreto pois induziria o cliente a alterar sua requisição, quando a ação correta é aguardar e tentar novamente.

## Consequências

- **Positivas**: consumidores da API conseguem distinguir com precisão o tipo de erro e reagir adequadamente (corrigir campo, corrigir lógica, ou aguardar retry).
- **Negativas**: alguns frameworks e ferramentas de validação automática assumem que qualquer erro de validação é 400; o uso de 422 pode exigir configuração extra em clientes que fazem essa distinção automaticamente.
