# ADR-05 — Estratégia de Testes

## Contexto

Um serviço com múltiplas camadas (domínio, casos de uso, infraestrutura, API REST) e integrações externas (MongoDB, ActiveMQ, serviço HTTP) requer uma estratégia de testes que equilibre velocidade de execução, cobertura real e confiabilidade.

## Decisão

Adotou-se uma pirâmide de testes com quatro níveis:

### 1. Testes Unitários

Cobrem validators, interactors e adaptadores de persistência de forma isolada via Mockito. Executados em cada build sem dependências externas.

### 2. Testes de Contrato (Spring Cloud Contract)

Verificam o contrato da API REST (request/response) de forma isolada usando `MockMvc` + `RestAssuredMockMvc`. Garantem que mudanças na controller não quebrem o contrato exposto aos consumidores. Executados junto ao `./gradlew test`.

### 3. Testes de Integração (TestContainers)

Sobem instâncias reais de MongoDB (`mongo:7.0`) e ActiveMQ (`apache/activemq-classic:5.18.3`) via TestContainers. Verificam fluxos end-to-end internos: persistência, publicação e consumo de mensagens, e o fluxo completo de criação de cotação com WireMock simulando o serviço externo. Executados junto ao `./gradlew test`.

### 4. Testes de Mutação (PITest)

Executados sob demanda via `./gradlew pitest`. Aplicam mutações no bytecode e verificam se os testes existentes detectam as alterações. Usam o conjunto de mutadores `STRONGER` para detectar assertivas fracas. Produzem relatórios HTML e XML em `build/reports/pitest/`.

### 5. Testes de Arquitetura (ArchUnit)

Verificam que as regras de isolamento da Clean Architecture são respeitadas em tempo de compilação de testes. Executados junto ao `./gradlew test`.

## Sobre mocks de banco de dados

Testes de integração utilizam instâncias reais via TestContainers, não mocks de MongoDB. Mocks de banco de dados introduzem divergências que mascaram problemas de queries e mapeamentos — o custo de subir um container real é justificado pela fidelidade do ambiente.

## Suporte a Colima (macOS)

O Gradle detecta automaticamente o socket do Colima em `~/.colima/default/docker.sock` quando não há `/var/run/docker.sock` disponível, configurando `DOCKER_HOST` dinamicamente. Ryuk está desabilitado (`TESTCONTAINERS_RYUK_DISABLED=true`) pois falha dentro da VM Colima; limpeza de containers é feita via shutdown hook da JVM.

## Convenção de nomenclatura de testes

Todos os métodos de teste seguem o padrão `given[Contexto]_when[Ação]_then[ResultadoEsperado]`, tornando explícita a pré-condição, a ação e o resultado esperado sem necessidade de documentação adicional.
