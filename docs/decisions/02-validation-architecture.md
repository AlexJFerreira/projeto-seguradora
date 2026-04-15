# ADR-02 — Arquitetura de Validação de Cotações

## Contexto

A criação de uma cotação envolve múltiplas regras de negócio interdependentes: produto ativo, oferta ativa, oferta pertencente ao produto, cobertura total, prêmio mensal, assistências e coberturas individuais. Centralizar todas as validações em um único método produziria código de difícil manutenção e extensão.

## Decisão

Adotou-se o padrão **Chain of Responsibility** com contexto compartilhado (`QuoteValidationContext`):

1. `QuoteValidationContext` agrega os dados necessários para todas as validações (cotação, produto, oferta) e é construído uma única vez no interactor.
2. Cada regra de negócio é encapsulada em uma classe `QuoteValidator` dedicada (ex.: `ProductActiveValidator`, `OfferBelongsToProductValidator`). Cada validator invoca o próximo elo via `validateNext(context)`, parando na primeira violação.
3. A montagem da cadeia é responsabilidade de `QuoteValidatorChainFactory`. O interactor recebe a factory por injeção de dependência e chama `chainFactory.build().validate(context)` — sem conhecer quais validators existem nem a ordem em que são aplicados.

## Estrutura da validação

```
QuoteValidatorChainFactory          ← interface em core/usecase/factory
    └── DefaultQuoteValidatorChainFactory  ← implementação em core/usecase/factory

QuoteValidator (abstrata)           ← core/domain/validation
    ├── ProductActiveValidator
    ├── OfferActiveValidator
    ├── OfferBelongsToProductValidator
    ├── CoveragesValidator
    ├── AssistancesValidator
    ├── MonthlyPremiumValidator
    └── TotalCoverageAmountValidator
```

`DefaultQuoteValidatorChainFactory.build()` instancia os validators e os encadeia via `linkWith()`, retornando sempre a cabeça da cadeia. Cada chamada a `build()` gera uma cadeia nova e independente, evitando problemas de estado compartilhado entre requisições (o método `linkWith()` é mutável).

## Justificativa

- **Separação de responsabilidades**: cada validator conhece apenas sua própria regra; a factory conhece a ordem; o interactor conhece apenas o contrato de execução.
- **Testabilidade**: cada validator é testado isoladamente; a factory é testada de forma integrada; o interactor testa orquestração com a factory mockada.
- **Extensibilidade**: adicionar uma nova regra implica criar um novo `QuoteValidator` e registrá-lo em `DefaultQuoteValidatorChainFactory`. O interactor permanece inalterado.
- **Falha rápida**: a validação interrompe na primeira regra violada, evitando chamadas externas desnecessárias.

## Sobre `Optional` como campo

`Optional` foi mantido como valor de retorno de gateways, não como campo de `QuoteValidationContext`. Conforme declarado por Brian Goetz (autor da API), `Optional` foi projetado para ser retorno de método, não para ser armazenado como estado. Usar `Optional` como campo introduz complexidade desnecessária e viola o contrato de design do tipo.

## Pré-condições de infra vs. validações de domínio

A verificação de existência de produto e oferta (`orElseThrow`) é tratada como **pré-condição de infraestrutura** no interactor, não como regra de domínio nos validators. Produto ou oferta inexistentes representam inconsistência nos dados de entrada (ex.: ID inválido), não uma violação de regra de negócio sobre a cotação em si.

## Consequências

- **Positivas**: código modular, alta cobertura de testes, fácil adição de regras.
- **Negativas**: overhead de criação do contexto de validação a cada requisição (custo negligenciável em comparação com chamadas externas).
