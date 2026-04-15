# ADR-01 — Estratégia de Cache para Produtos e Ofertas

## Contexto

A criação de uma cotação requer a busca de informações de produto e oferta em um serviço externo via HTTP. Consultas repetidas ao mesmo produto ou oferta durante o processo de cotação gerariam latência desnecessária e dependência direta da disponibilidade do serviço externo.

## Decisão

Adotou-se cache local em memória (Caffeine) com TTL de 1 hora para os resultados das chamadas aos clientes `ProductClient` e `OfferClient`.

## Justificativa

- A frequência de modificação de produtos e ofertas é desconhecida, mas assume-se baixa (dados cadastrais raramente mudam em janelas de minutos).
- A volumetria de cotações é desconhecida, mas cache em memória elimina a complexidade operacional de um cache distribuído sem comprometer a consistência para o cenário atual.
- TTL de 1 hora é um ponto de partida conservador: evita dados excessivamente desatualizados e ainda reduz significativamente chamadas externas em picos de carga.

## Consequências

- **Positivas**: redução de latência, menor acoplamento à disponibilidade do serviço externo, implementação simples.
- **Negativas**: cache não é compartilhado entre instâncias (problema em cenário multi-instância); dados podem ficar defasados por até 1 hora após uma atualização no serviço externo.

## Evolução esperada

Conforme métricas do sistema sejam coletadas, a estratégia pode evoluir para:
1. Aumentar o TTL caso atualizações de produto/oferta sejam raras.
2. Migrar para cache distribuído (Redis, etc.) quando o deployment for multi-instância.
3. Implementar invalidação por evento (cache eviction via mensageria) se a consistência imediata se tornar requisito.
