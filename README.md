# StudyMatch

Aplicação full-stack para a formação automática de grupos de estudantes, com base no histórico académico e nas competências acumuladas ao longo do curso.

Projeto desenvolvido no âmbito da unidade curricular de **Qualidade de Software**, na Universidade Portucalense (UPT).

## Contexto

Em muitos contextos académicos, os grupos de trabalho são formados de forma aleatória, por amizade ou disponibilidade momentânea, sem aproveitar o conhecimento e as competências que os estudantes acumulam ao longo do curso. O StudyMatch propõe-se resolver isto, construindo uma representação de cada estudante e usando-a para apoiar a formação de grupos.

Dois problemas centrais guiam o desenho do sistema:

- **Cold start:** como representar um estudante com pouco ou nenhum histórico académico.
- **Matching:** como usar o histórico e as competências para formar grupos.

## Estado atual: versão 1.0.0 (Sprint 3)

**Sprint 2: perfil do estudante e cold start**
- Gestão de estudantes (criar, listar, editar) com persistência.
- Histórico académico: unidades curriculares, inscrições e notas.
- **Perfil do estudante** por competência, com nível, confiança e origem, calculado a partir das notas.
- **Cold start:** questionário de auto-declaração que perde peso à medida que há notas.
- **Explicação do perfil** ("Porquê este valor?").

**Sprint 3: formação automática de grupos e qualidade**
- **Contexto de formação de grupos**: nome, estudantes elegíveis e data de criação.
- **Geração automática de grupos** de 4 ou 5 estudantes (ex.: 23 estudantes → 5+5+5+4+4); números sem solução (6, 7, 11 ou menos de 4) são recusados com uma mensagem clara.
- **Estratégia de matching** que combina cobertura de competências, equilíbrio de médias e distribuição dos estudantes em cold start (ver [estratégia de matching](docs/ESTRATEGIA_MATCHING.md)).
- **Funcionalidade própria da equipa:** pesos do matching configuráveis no ecrã, explicação de cada grupo, histórico de gerações e gerações reproduzíveis através de uma semente.
- Grupos **guardados na base de dados** e consultáveis mais tarde.
- **Novo aspeto do frontend:** navegação com ícones, avatares dos estudantes, um cartão por competência no perfil e um cartão por grupo.
- **Segurança:** cabeçalhos de segurança em todas as respostas da API, na sequência da análise com o OWASP ZAP.
- Testes JUnit 5 (unitários e de regressão), coleção Postman automatizada, testes de desempenho com JMeter, análise com JaCoCo e SonarQube Cloud e avaliação de segurança com OWASP ZAP.

## Qualidade em números (versão 1.0.0)

| Indicador | Resultado |
|---|---|
| Testes JUnit | 152, todos a passar (84 no fim do Sprint 2, que continuam a correr como testes de regressão) |
| Asserções Postman | 84 |
| Cobertura de linhas / ramos (JaCoCo) | 81,4 % / 80,8 % |
| Código duplicado / problemas de manutenibilidade (SonarQube) | 0,0 % / 0 (Quality Gate: *Passed*) |
| Geração de grupos em carga (JMeter, 20 utilizadores) | tempo médio 441 ms → 183 ms e p95 991 ms → 321 ms depois da melhoria de desempenho |

Detalhes e interpretação no [registo de qualidade e melhorias](docs/qualidade/REGISTO_QUALIDADE.md).

## Stack tecnológica

| Camada | Tecnologia |
|---|---|
| Frontend | React (Vite) |
| Backend | Java 21 + Spring Boot 3 (API REST) |
| Persistência | PostgreSQL ou H2 (Spring Data JPA) |
| Build | Maven (Maven Wrapper) |
| Testes | JUnit 5 + Mockito |

## Pré-requisitos

- Java 21 (JDK)
- Node.js 20 ou superior
- Docker (opcional, só para usar PostgreSQL)

## Como correr o projeto

### 1. Backend

No Windows usar `mvnw.cmd` em vez de `./mvnw`. O backend fica em http://localhost:8080.

```bash
cd backend
```

Escolher **uma** das opções de base de dados:

| Opção | Comando | Os dados ficam guardados? |
|---|---|---|
| **H2 em ficheiro** (recomendada) | `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2file` | Sim, na pasta `backend/data` |
| PostgreSQL (Docker) | `docker compose up -d` na raiz e depois `./mvnw spring-boot:run` | Sim |
| H2 em memória | `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2` | Não, perdem-se ao parar |

No PowerShell, o argumento do perfil leva aspas: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2file"`.

Ao arrancar pela primeira vez, o backend insere automaticamente as competências, as unidades curriculares e as respetivas contribuições (não duplica nas execuções seguintes).

**Dados de demonstração (23 estudantes):** acrescentar o perfil `demo` cria 23 estudantes (números 90001 a 90023): 18 com notas e 5 em cold start, só com auto-declaração. Não duplica se já existirem.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2file,demo
```

No PowerShell: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2file,demo"`.

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

O frontend fica em http://localhost:5173 e comunica com o backend através de `/api`.

### 3. Testes e build do backend

```bash
cd backend
./mvnw clean test package   # compila, executa todos os testes e gera o artefacto em target/
./mvnw clean verify         # o mesmo, e gera o relatório de cobertura em target/site/jacoco/index.html
```

Executar o artefacto gerado:

```bash
java -jar target/studymatch-backend-1.0.0.jar --spring.profiles.active=h2file
```

O nome do ficheiro `.jar` acompanha a versão definida no `pom.xml`.

### 4. Testes de integração, desempenho, qualidade e segurança

| O quê | Onde | Como |
|---|---|---|
| Postman (testes de API automatizados) | [`postman/`](postman/) | Importar a coleção e o ambiente no Postman e usar **Run collection**, ou `newman run` (instruções em `postman/LEIAME.md`) |
| JMeter (desempenho) | [`performance/`](performance/) | Plano `StudyMatch_Geracao.jmx`; instruções e resultados em `performance/LEIAME.md` |
| JaCoCo (cobertura) | [`docs/qualidade/COBERTURA_JACOCO.md`](docs/qualidade/COBERTURA_JACOCO.md) | `./mvnw clean verify` e abrir `backend/target/site/jacoco/index.html` |
| SonarQube Cloud (análise estática) | [`docs/qualidade/SONARQUBE.md`](docs/qualidade/SONARQUBE.md) | `./mvnw -B clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211:sonar` com a variável `SONAR_TOKEN` definida (o token nunca vai para o repositório) |
| OWASP ZAP e testes manuais (segurança) | [`seguranca/`](seguranca/) | `seguranca/ANALISE_ZAP.md` e `seguranca/TESTES_MANUAIS.md` |

## API

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/api/status` | Estado da aplicação |
| GET, POST | `/api/estudantes` | Listar e criar estudantes |
| GET, PUT | `/api/estudantes/{id}` | Consultar e atualizar um estudante |
| GET | `/api/unidades-curriculares` | Listar unidades curriculares |
| GET | `/api/competencias` | Listar competências |
| GET, POST | `/api/estudantes/{id}/inscricoes` | Listar e registar inscrições e notas |
| PUT | `/api/estudantes/{id}/inscricoes/{inscricaoId}` | Corrigir a nota de uma inscrição |
| GET, POST | `/api/estudantes/{id}/auto-declaracao` | Questionário de cold start |
| GET | `/api/estudantes/{id}/perfil` | Perfil do estudante, com explicação |
| POST | `/api/contextos-grupos` | Criar um contexto: `{ "nome": "...", "estudanteIds": [1, 2, ...] }` |
| GET | `/api/contextos-grupos/{id}` | Consultar um contexto |
| POST | `/api/contextos-grupos/{id}/geracoes` | Gerar grupos (corpo opcional: `{ "pesos": {...}, "semente": 42 }`) |
| GET | `/api/contextos-grupos/{id}/geracoes` | Histórico de gerações de um contexto |
| GET | `/api/geracoes/{idGeracao}` | Consultar os grupos de uma geração |

Os erros são devolvidos como `{ "erro": "mensagem" }` com os códigos 400 (dados inválidos), 404 (não existe), 409 (duplicado) ou 422 (número de estudantes sem distribuição válida em grupos de 4 ou 5).

## Guião da demonstração

| Cenário | Passos |
|---|---|
| **A. Estudante com histórico** | Registar um estudante. No separador *Notas*, registar Bases de Dados 16, Algoritmos e Estruturas de Dados 14 e Laboratório de Tecnologias Web 18. No separador *Perfil*, ver BD 80, PROG 77,5, ALG 70, WEB 90. **Alterar uma nota** e ver o perfil mudar |
| **B. Cold start** | Registar um estudante novo: o perfil aparece sem dados. No *Questionário*, responder e ver o perfil inicial (origem auto-declarada, confiança 40%). Registar uma nota e ver a origem passar a mista, com a auto-declaração a perder peso |
| **C. Funcionalidade própria** | No *Perfil*, clicar em **Porquê este valor?** numa competência e mostrar as notas e os pesos que a produziram |
| **D. Formação de grupos** | Arrancar com o perfil `demo`. No separador *Grupos*, dar um nome ao contexto, carregar em **Selecionar todos** (23 estudantes) e em **Criar contexto**. Carregar em **Gerar grupos**: aparecem 5 grupos (5+5+5+4+4), cada um com a explicação; os estudantes em cold start (os 5 só com questionário e os que têm notas em poucas UCs) ficam espalhados pelos grupos |
| **E. Funcionalidade própria** | Mudar os pesos (por exemplo, dar mais peso ao equilíbrio de médias) e gerar outra vez; comparar no histórico. Alterar uma nota de um estudante e gerar de novo |
| **F. Configuração impossível** | Criar um contexto com 6 estudantes e tentar gerar: aparece a mensagem de que não há distribuição válida |
| **G. Testes e build** | `cd backend` e `./mvnw clean test`, com `BUILD SUCCESS`; correr a coleção Postman |

## Documentação

- [Casos de uso](docs/casos-de-uso.md)
- [Modelo de domínio](docs/modelo-dominio.md)
- [Arquitetura](docs/arquitetura.md)
- [Decisões de design do Sprint 2](docs/design-sprint2.md)
- [Estratégia de matching (Sprint 3)](docs/ESTRATEGIA_MATCHING.md)
- [Registo de qualidade e melhorias](docs/qualidade/REGISTO_QUALIDADE.md)
- [Cobertura de testes (JaCoCo)](docs/qualidade/COBERTURA_JACOCO.md)
- [Análise estática (SonarQube Cloud)](docs/qualidade/SONARQUBE.md)
- [Métrica da equipa](docs/qualidade/METRICA_EQUIPA.md)
- [Testes de desempenho (JMeter)](performance/LEIAME.md)
- [Testes de integração (Postman)](postman/LEIAME.md)
- [Análise de segurança com o OWASP ZAP](seguranca/ANALISE_ZAP.md)
- [Testes manuais de segurança](seguranca/TESTES_MANUAIS.md)
- [Instruções do frontend](frontend/README.md)
- [Histórico de versões](CHANGELOG.md) e [notas da versão 1.0.0](RELEASE_NOTES_v1.0.0.md)
- [Decisões técnicas](DECISIONS.md)
- [Guia de contribuição](CONTRIBUTING.md) (workflow, convenções, Definition of Done)

## Equipa

- Inês Rodrigues
- Beatriz Silva
- Miguel Silva
- Diogo Garcia

## Workflow de desenvolvimento

`Issue → Branch → Implementação → Pull Request → Review → Merge`

Detalhes em [CONTRIBUTING.md](CONTRIBUTING.md).
