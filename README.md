# Pedacin de Papel — Backend

Sistema de gerenciamento de pedidos de uma pequena empresa de produtos personalizados (produtos 3D, impressos e personalizados). Controla **clientes**, **pedidos**, **estoque de materiais** e o **histórico de alterações** de cada pedido.

O front-end (HTML/CSS/JS + Supabase) foi entregue na primeira etapa. Este repositório contém o **backend em Spring Boot**, seguindo o padrão do projeto de referência do professor (`assistencia-uniesp`).

> **Conteúdo:** modelagem do domínio (entidades JPA com regras de negócio), arquitetura documentada e a API REST completa (controllers, services, DTOs e mappers) dos módulos de clientes, materiais e pedidos. Não há login/perfis de acesso.

## Equipe

<!-- Preencher com os nomes dos integrantes -->
- Nome 1
- Nome 2

## Tecnologias

Java 21 · Spring Boot 4.1.1 · Spring Data JPA (Hibernate) · Flyway · PostgreSQL 17 (Docker) · H2 (perfil `local`) · Lombok · Bean Validation · JUnit 5 / AssertJ · Maven Wrapper

## Entidades do domínio

| Entidade | Papel |
|---|---|
| `ClienteEntity` | Cliente da empresa (pode ser inativado). |
| `PedidoEntity` | **Raiz do agregado.** Pedido com tipo, origem, status, valores, datas, pagamento e retrabalho. |
| `PedidoMaterialEntity` | Entidade associativa Pedido × Material (quantidade e se já foi baixada do estoque). |
| `MaterialEntity` | Item de estoque (quantidade, estoque mínimo). |
| `HistoricoPedidoEntity` | Registro de cada alteração relevante do pedido (campo, valor antigo, valor novo). |
| `StatusPedido`, `TipoPedido`, `OrigemPedido` | Enums do domínio. |

### Diagrama de classes (UML)

![Diagrama de classes](docs/diagrama-de-classes.png)

Arquivos em `docs/`: `diagrama-de-classes.png`, `.pdf`, `.svg` e o modelo-fonte `diagrama-de-classes.mmd` (Mermaid). O diagrama foi conferido contra o código (atributos, métodos e constantes de cada classe).

### Relacionamentos JPA e multiplicidades

| Relação | Multiplicidade | Mapeamento |
|---|---|---|
| Cliente → Pedido | 1 para 0..* | `@OneToMany(mappedBy="cliente")` / `@ManyToOne(LAZY, optional=false)` |
| Pedido → PedidoMaterial | 1 para 0..* (composição) | `@OneToMany(cascade=ALL, orphanRemoval=true)` / `@ManyToOne` |
| Pedido → HistoricoPedido | 1 para 0..* (composição) | `@OneToMany(cascade=ALL, orphanRemoval=true)` / `@ManyToOne` |
| PedidoMaterial → Material | 0..* para 1 | `@ManyToOne(LAZY, optional=false)` |

Pedido × Material é uma relação **N:N que possui atributos** (`quantidade`, `baixado`). Por isso foi modelada com a entidade associativa `PedidoMaterialEntity` (dois `@ManyToOne`) em vez de `@ManyToMany`. `@OneToOne` não foi necessário.

### Métodos modificadores de estado (sem setters genéricos)

Nenhuma entidade expõe setters públicos. Toda mudança passa por um método com nome do domínio, que valida as regras:

- **Cliente:** `alterarDados`, `ativar`, `inativar`, `adicionarPedido`, `removerPedido`
- **Material:** `alterarDados`, `debitarEstoque`, `reporEstoque`, `corrigirEstoque`, `ativar`, `inativar`
- **Pedido:** `alterarDados`, `marcarComoPago`, `desfazerPagamento`, `substituirItens`, `aguardarMaterial`, `voltarParaPendente`, `iniciarProducao`, `concluir`, `entregar`, `reabrirParaRetrabalho`, `prepararExclusao`

### Regras de negócio protegidas pelo domínio

- Fluxo de status: `PENDENTE` / `AGUARDANDO_MATERIAL` → `EM_PRODUCAO` → `CONCLUIDO` → `ENTREGUE` (final). `CONCLUIDO` pode voltar a `EM_PRODUCAO` como **retrabalho**.
- O estoque é **baixado** ao entrar em produção e **devolvido** ao sair dela; não permite estoque negativo.
- Entrega com **saldo a receber** exige confirmação explícita (`entregar(confirmarSaldoPendente, ...)`).
- Pedido entregue não pode ser alterado; pedido concluído/entregue não pode ser excluído.
- Cliente inativo não recebe novos pedidos.
- Entrada ≤ valor total; data de entrega ≥ data do pedido.
- Alterações de descrição, data de entrega, valor e tipo geram histórico (flag `alterado`).

## Arquitetura escolhida

**Arquitetura em camadas, organizada como Monólito Modular (pacotes por módulo/funcionalidade), com modelo de domínio rico.**

Cada módulo (`cliente`, `material`, `pedido`) tem as camadas `controller → service → repository → entity`, mais `dto` e `mapper`. As regras de negócio ficam **dentro das entidades**, e não espalhadas em services.

### Justificativa

**Necessidades do negócio**
- Empresa pequena (cerca de 8 pessoas), com um único local de operação e um fluxo simples: cadastrar clientes, registrar pedidos, controlar estoque e acompanhar entregas.
- As regras são importantes (estoque, saldo na entrega, histórico), mas não exigem alta escala nem integrações complexas. Um único sistema implantado em um só lugar atende.
- Baixo orçamento: um único serviço e um único banco reduzem custo de hospedagem e manutenção.

**Complexidade do sistema**
- Complexidade moderada: CRUD com regras de negócio e um agregado central (Pedido). Camadas separam responsabilidades (HTTP, regra, persistência) sem burocracia.
- Colocar as regras nas entidades evita um "modelo anêmico" e garante que nenhuma regra seja burlada por um setter.
- **Microsserviços** foram descartados: adicionariam rede, deploy múltiplo e consistência distribuída sem ganho real. **Arquitetura hexagonal completa** também foi descartada: portas e adaptadores para um sistema deste porte seriam excesso de engenharia.
- A divisão por módulos deixa o sistema pronto para crescer (ex.: virar serviços separados no futuro) sem reescrever.

**Características da equipe**
- Equipe de estudantes, com experiência inicial em Spring. Camadas e pacotes por módulo são fáceis de entender e de dividir entre os integrantes (um módulo por pessoa, com poucos conflitos no Git).
- É a mesma estrutura do projeto de referência do professor, o que facilita revisão e aprendizado.

### Organização do código

```
pedacin-de-papel-backend
├── docker/docker-compose.yml          # PostgreSQL local
├── docs/                              # diagrama de classes (png, pdf, svg, mmd)
├── pom.xml
└── src
    ├── main
    │   ├── java/br/edu/uniesp/pedacin
    │   │   ├── PedacinApplication.java
    │   │   ├── config/exception/      # tratamento global de erros (ProblemDetail)
    │   │   ├── shared/                # exceções e utilitários comuns
    │   │   └── internal/              # um pacote por módulo
    │   │       ├── cliente/  {controller, dto, entity, mapper, repository, service}
    │   │       ├── material/ {controller, dto, entity, mapper, repository, service}
    │   │       └── pedido/   {controller, dto, entity, mapper, repository, service}
    │   │   (config/web: CORS)
    │   └── resources
    │       ├── application.yaml, application-local.yaml
    │       └── db/migration/          # Flyway: V1..V5
    └── test/java/...                  # testes das regras de domínio
```

Fluxo de uma requisição: `controller` (HTTP + validação do DTO) → `service` (transação e orquestração) → `entity` (regras de negócio) → `repository` (persistência). Os `mapper` convertem entidade ⇄ DTO; os services nunca devolvem entidades.

## API REST

Erros seguem o padrão `ProblemDetail`: **404** recurso não encontrado, **422** regra de negócio violada, **400** dados inválidos, **409** conflito no banco.
Listagens são paginadas (`?page=0&size=10&sort=campo,asc`).

**Clientes** — `/clientes`

| Método | Rota | Ação |
|---|---|---|
| POST | `/clientes` | Cadastra (nome único) |
| GET | `/clientes`, `/clientes/{id}` | Lista / busca |
| PATCH | `/clientes/{id}` | Altera dados |
| PATCH | `/clientes/{id}/ativar`, `/inativar` | Ativa / inativa |
| DELETE | `/clientes/{id}` | Exclui (só se não tiver pedidos) |

**Materiais (estoque)** — `/materiais`

| Método | Rota | Ação |
|---|---|---|
| POST | `/materiais` | Cadastra (nome único) |
| GET | `/materiais`, `/materiais/{id}` | Lista / busca (com `reservado`, `disponivel`, `abaixoDoMinimo`) |
| PATCH | `/materiais/{id}` | Altera nome, unidade e mínimo |
| PATCH | `/materiais/{id}/repor-estoque` | Entrada de material |
| PATCH | `/materiais/{id}/corrigir-estoque` | Correção de inventário |
| PATCH | `/materiais/{id}/ativar`, `/inativar` | Ativa / inativa |
| DELETE | `/materiais/{id}` | Exclui (só se nunca usado em pedido) |

**Pedidos** — `/pedidos`

| Método | Rota | Ação |
|---|---|---|
| POST | `/pedidos` | Cria (com lista opcional de materiais) |
| GET | `/pedidos?clienteId=&status=` | Lista com filtros opcionais |
| GET | `/pedidos/{id}` | Detalhe com itens e histórico |
| PATCH | `/pedidos/{id}` | Altera dados (gera histórico) |
| PUT | `/pedidos/{id}/itens` | Substitui os materiais do pedido |
| PATCH | `/pedidos/{id}/aguardar-material`, `/pendente`, `/iniciar-producao`, `/concluir` | Transições de status |
| PATCH | `/pedidos/{id}/entregar` | Entrega (`{"confirmarSaldoPendente": true}` se houver saldo) |
| PATCH | `/pedidos/{id}/retrabalho` | Reabre pedido concluído |
| PATCH | `/pedidos/{id}/pagar`, `/desfazer-pagamento` | Pagamento |
| DELETE | `/pedidos/{id}` | Exclui (não permite concluído/entregue) |

As ações de status e pagamento aceitam o corpo opcional `{"responsavel": "Ana"}`, que vai para o histórico (padrão: "Sistema").

Exemplo:

```bash
curl -X POST localhost:8080/clientes -H "Content-Type: application/json" \
  -d '{"nome":"Maria Silva","telefone":"(83) 99999-0000"}'

curl -X POST localhost:8080/pedidos -H "Content-Type: application/json" \
  -d '{"clienteId":1,"tipo":"IMPRESSO","descricao":"100 convites","valor":100,"entrada":30,
       "dataPedido":"2026-11-18","dataEntrega":"2026-11-25"}'
```

Valores aceitos: `tipo` = `PRODUTO_3D | IMPRESSO | PERSONALIZADO`; `origem` = `WHATSAPP | INSTAGRAM | PRESENCIAL | OUTRO`.

## Como executar

**Pré-requisitos:** JDK 21. (Docker só é necessário para usar PostgreSQL.)

### Opção 1 — Rápida, com H2 em memória (perfil `local`, padrão)

```bash
./mvnw spring-boot:run
```

Console do H2: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:testdb`).

### Opção 2 — PostgreSQL com Docker

```bash
docker compose -f docker/docker-compose.yml up -d

export SPRING_PROFILES_ACTIVE=postgres
export DB_URL=jdbc:postgresql://localhost:5432/pedacin
export DB_USERNAME=postgres
export DB_PASSWORD=123456
./mvnw spring-boot:run
```

As tabelas são criadas pelo Flyway (`db/migration`) e validadas pelo Hibernate (`ddl-auto: validate`).

### Testes

```bash
./mvnw test
```

Os testes cobrem o mapper de pedidos e as regras de domínio de Cliente, Material e Pedido (transições de status, estoque, saldo na entrega, histórico, retrabalho, etc.).

## Entrega (Google Sala de Aula)

1. Link do repositório GitHub.
2. Diagrama de classes UML: `docs/diagrama-de-classes.png` (ou `.pdf`).
3. Justificativa da arquitetura: seção **Arquitetura escolhida** deste README.
