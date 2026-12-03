# Arquitetura — StudyMatch

Arquitetura proposta no Sprint 1 e **atualizada no Sprint 3** com o módulo de formação de grupos (secção 7). As secções 1 a 6 continuam válidas.

## 1. Diagrama

```mermaid
flowchart LR
    U["Utilizador<br/>(browser)"] --> FE["Frontend<br/>React"]
    FE -- "HTTP / JSON<br/>/api" --> C

    subgraph BE["Backend - Spring Boot"]
        C["Controller<br/>API REST"] --> S["Service<br/>lógica de negócio"]
        S --> M["Model<br/>domínio"]
        S --> R["Repository<br/>Spring Data JPA"]
    end

    R --> DB[("PostgreSQL")]
```

## 2. Componentes e responsabilidades

| Componente | Responsabilidade | Depende de |
|---|---|---|
| **Frontend (React)** | Interface do utilizador. Apresenta dados e envia pedidos à API. Não contém regras de negócio. | API REST |
| **Controller** | Expõe os endpoints REST, valida o formato dos pedidos e traduz erros em códigos HTTP. | Service |
| **Service** | Contém a lógica de negócio e as regras do domínio (ex.: cálculo do perfil, cold start, score de compatibilidade). | Model, Repository |
| **Model** | Entidades e conceitos do domínio, com as suas invariantes. | — |
| **Repository** | Acesso aos dados (Spring Data JPA). Isola o resto da aplicação da base de dados. | Base de dados |
| **Base de dados (PostgreSQL)** | Armazenamento persistente. | — |

As dependências apontam sempre para dentro: o frontend depende da API, os controllers dos serviços, os serviços do modelo e dos repositórios. Um controller nunca acede diretamente a um repository.

## 3. Comunicação entre frontend e backend

- API **REST** com mensagens em **JSON**, sob o prefixo `/api`.
- Em desenvolvimento, o servidor do frontend (Vite) reencaminha os pedidos `/api` para o backend (`localhost:8080`), evitando problemas de CORS.
- Códigos HTTP usados: `200` (sucesso), `201` (criado), `400` (pedido inválido), `404` (não encontrado), `409` (conflito) e, desde o Sprint 3, `422` (número de estudantes sem distribuição válida em grupos de 4 ou 5).
- Os erros têm sempre o formato `{ "erro": "mensagem" }`, produzido num único sítio (`ApiExceptionHandler`), e nunca incluem detalhes internos.

## 4. Persistência

- **Spring Data JPA** com **PostgreSQL**.
- O esquema é gerado a partir das entidades nesta fase (`ddl-auto=update`). Quando o modelo estabilizar, passa-se a migrações versionadas (ex.: Flyway).
- Perfil `h2` (base de dados em memória) disponível para desenvolver e testar sem instalar PostgreSQL.
- PostgreSQL de desenvolvimento via `docker-compose.yml`.

## 5. Onde residem as regras de negócio

- **Service e Model.** Validações de domínio (nota entre 0 e 20, número de aluno único, pesos entre 0 e 1) e cálculos (perfil, confiança, compatibilidade).
- **Controller:** apenas validação de formato (campos obrigatórios).
- **Frontend:** apenas validações de conveniência para o utilizador; o backend valida sempre.

## 6. Preparação para a mudança

- A lógica de perfil e de matching fica isolada em serviços, para poder trocar fórmulas, pesos ou estratégias sem alterar a API nem a persistência.
- As competências e os seus pesos são dados, não código, para serem configuráveis.
- A estrutura de pacotes por camada facilita acrescentar funcionalidades (ex.: formação de grupos) sem reestruturar o projeto.

## 7. Sprint 3: módulo de formação de grupos

### 7.1 Diagrama

```mermaid
flowchart LR
    FE["Frontend React<br/>separador Grupos"] -- "/api/contextos-grupos<br/>/api/geracoes" --> CG

    subgraph G["pt.studymatch.grupos"]
        CG["web<br/>ControladorGrupos"] --> SG["servico<br/>ServicoGrupos"]
        SG --> GG["núcleo<br/>GeradorGrupos<br/>CalculadoraTamanhosGrupos<br/>PesosMatching"]
        SG --> PP["perfis<br/>PerfilEstudanteProvider"]
        SG --> RP["persistencia<br/>repositórios JPA"]
    end

    AD["AdaptadorPerfisSprint2"] -. implementa .-> PP
    AD --> PS["PerfilService<br/>(Sprint 2)"]
    RP --> DB[("PostgreSQL / H2")]
    PS --> DB
```

### 7.2 Responsabilidades

| Pacote | Responsabilidade |
|---|---|
| `grupos` (núcleo) | Algoritmo de matching **sem Spring nem base de dados**: tamanhos dos grupos, pontuação e distribuição. Testado com testes unitários simples. |
| `grupos.perfis` | Interface `PerfilEstudanteProvider` e o `AdaptadorPerfisSprint2`, que converte o perfil do Sprint 2 (notas e cold start) para o formato do algoritmo. |
| `grupos.servico` | Regras do caso de uso: validar o contexto, gerar, guardar e consultar gerações. |
| `grupos.persistencia` | Entidades `ContextoGrupos`, `GeracaoGrupos` e `GrupoPersistido` (com os membros guardados como `MembroGrupo` embutido) e os repositórios. |
| `grupos.web` | Endpoints REST. |
| `grupos.api` | Objetos de pedido e de resposta (DTOs). |

### 7.3 Decisões

- **O algoritmo não conhece a base de dados nem o perfil do Sprint 2.** Recebe uma lista de `EstudanteParaMatching`. Assim pode ser testado isoladamente e pode mudar sem mexer na persistência (secção 6).
- **Ligação ao Sprint 2 através de uma interface** (`PerfilEstudanteProvider`, com o adaptador como implementação). O perfil usado na formação de grupos é o mesmo que o estudante vê no ecrã, com a mesma estratégia de cold start.
- **Cada geração é guardada com a semente e os pesos usados.** Permite consultar e reproduzir gerações antigas, e explicar porque saiu aquele resultado.
- **Os membros de cada grupo são guardados como cópia** (nome, média, competências, cold start). Uma geração antiga não muda quando as notas mudam.
- **Segurança:** um filtro (`CabecalhosSegurancaFiltro`) acrescenta cabeçalhos de segurança a todas as respostas, depois da análise com o OWASP ZAP.
