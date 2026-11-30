# Análise estática com o SonarQube Cloud — StudyMatch (Sprint 3)

Responsável: Diogo Garcia (Membro 4) · Issue S3-17

## 1. Ferramentas e como repetir a análise

| Ferramenta | Para quê | Onde ver |
|---|---|---|
| **JaCoCo** 0.8.16 (no `backend/pom.xml`) | Cobertura de linhas e de ramos | `backend/target/site/jacoco/index.html`, depois de `.\mvnw.cmd clean verify` |
| **SonarQube Cloud** (projeto `beatriz010706_studymatch`) | Complexidade, duplicação, problemas de manutenibilidade, fiabilidade e segurança | https://sonarcloud.io/project/overview?id=beatriz010706_studymatch |

Método usado: **Método A da ficha (análise manual a partir do computador)**. Na pasta `backend`, no PowerShell:

```
$env:SONAR_TOKEN = "<token pessoal; nunca fazer commit dele>"
.\mvnw.cmd -B clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211:sonar
```

As chaves do projeto já estão no `pom.xml` (`sonar.projectKey`, `sonar.organization` e o caminho do relatório do JaCoCo). A análise automática está desligada no SonarQube Cloud, como a ficha exige.

Também é possível correr a análise pelo GitHub Actions (Método B da ficha): **Actions → SonarQube Cloud - manual analysis → Run workflow**. É preciso o secret `SONAR_TOKEN` no repositório.

---

## 2. Análises realizadas

| N.º | Data | Código analisado | Para quê |
|---|---|---|---|
| 0 | 28/11/2026 | `main` no fim do Sprint 2 (sem código do Sprint 3) | Ponto de partida |
| 1 | 30/11/2026 | `main` depois dos PRs P1 a P4 (commit `e6774c8`) (formação de grupos completa) | "Antes" das melhorias do Sprint 3 |
| 2 | ___/12/2026 | `main` depois das melhorias R1, R2 e da correção de segurança | "Depois" |

### 2.1 Análise 0 — Sprint 2 (valores reais)

| Indicador | Resultado | Interpretação |
|---|---|---|
| Problemas de manutenibilidade | 0 (nota A) | O SonarQube não encontrou problemas de legibilidade nem de estrutura no código do Sprint 2. |
| Fiabilidade (possíveis bugs) | 0 (nota A) | Nenhum possível bug detetado. |
| Segurança | 0 vulnerabilidades, 0 *security hotspots* (nota A) | Nada a rever do ponto de vista da análise estática. |
| Linhas duplicadas | 0,0 % | Sem código repetido. |
| Cobertura de testes | 74,4 % | Cerca de três quartos do código são executados pelos 84 testes; o restante não é testado. |
| Quality Gate | *Not computed* | Na primeira análise ainda não há "código novo" com que comparar. |

Como o Sprint 2 saiu limpo, os achados para analisar e melhorar vêm do código novo do Sprint 3 (análise 1).

### 2.2 Análise 1 — depois da formação de grupos (antes das melhorias)

| Métrica | Resultado | Onde ver |
|---|---|---|
| Line Coverage | 74,0 % (680 de 919 linhas) | JaCoCo `index.html` → linha Total, coluna *Lines* (o SonarQube mostra 74,1 %, porque junta linhas e ramos) |
| Branch Coverage | 74,3 % (214 de 288 ramos) | JaCoCo → coluna *Branches* |
| Cyclomatic Complexity (total) | 389 (complexidade cognitiva: 184) | SonarQube → Measures → Complexity |
| Classe ou método mais complexo | Classes: `GeradorGrupos` e `ServicoGrupos` (44 cada). Método: `GeradorGrupos.distribuirEmSerpentina` (10) | SonarQube → Measures → Complexity → List |
| Duplicated Lines | 0,0 % | SonarQube → Measures → Duplications |
| Problemas de manutenibilidade | 0 (nota A) | SonarQube → Issues → *Maintainability* |
| Fiabilidade / segurança / hotspots | Fiabilidade: 1 problema (nota D) · Segurança: 0 (nota A) · Hotspots: 0 (nota A) | SonarQube → Overview |
| Quality Gate | **Failed**: 2 condições no código novo (Reliability Rating D, exigido A; Coverage 73,8 %, exigido ≥ 80 %) | SonarQube → Summary → *New Code* |
| Testes automáticos (métrica da equipa) | JUnit: 124 · asserções Postman: — (coleção ainda não está na `main`) | Saída do `mvnw` (`Tests run`) e do Newman |

![Overview do SonarQube — antes](sonar_antes_overview.png)
![Quality Gate (código novo) — antes](sonar_antes_quality_gate.png)
![Complexidade por ficheiro — antes](sonar_antes_complexidade.png)
![Issue encontrada — antes](sonar_antes_issues.png)
![Cobertura JaCoCo — antes](jacoco_antes.png)

**Complexidade.** As classes mais complexas são o `GeradorGrupos` e o `ServicoGrupos`, ambas com complexidade ciclomática 44. No `ServicoGrupos` esse valor está repartido por 15 métodos pequenos (o maior, `validarIds`, tem 7). O método mais complexo é o `GeradorGrupos.distribuirEmSerpentina` (complexidade 10, contada no código com as regras do SonarQube): tem um ciclo sobre os estudantes, um `while` para saltar grupos já cheios e várias condições para inverter o sentido da serpentina nas pontas. Consideramos esta complexidade aceitável, porque é o núcleo do algoritmo, está isolado do Spring e da base de dados e é coberto pelo `GeradorGruposTest` (o pacote `grupos` tem 96 % das linhas e 81 % dos ramos cobertos). Se o algoritmo crescer, o primeiro passo seria extrair a parte de "procurar o próximo grupo com lugar" para um método próprio.

**Quality Gate.** Falhou por duas razões, ambas no código novo do Sprint 3: (1) a nota de fiabilidade desceu para D por causa de um único problema num teste (ver secção 3); (2) a cobertura do código novo (73,8 %) ficou abaixo dos 80 % exigidos, sobretudo por causa dos controllers dos grupos (testados pela coleção Postman e não pelo JUnit) e do `AdaptadorPerfisSprint2` (34 % de linhas cobertas).

---

## 3. Problema do SonarQube analisado (secção 9.4)

| Passo | Texto |
|---|---|
| **Finding** (o que o SonarQube diz, regra e ficheiro) | *"Replace this 'assert' statement with an assertion from the testing framework"*. Fiabilidade, severidade alta. Ficheiro `src/test/java/pt/studymatch/grupos/CalculadoraTamanhosGruposTest.java`, linha 33 (`assert tamanho == 4 \|\| tamanho == 5;`). É o único problema do projeto, e é ele que faz a nota de fiabilidade descer de A para D e uma das condições do Quality Gate falhar. |
| **Why it matters** (porque importa para a manutenção) | O `assert` do Java só é verificado quando a JVM corre com a opção `-ea`. O Maven ativa-a por omissão, mas noutro ambiente (por exemplo, um IDE configurado de outra forma) a linha é ignorada e o teste passa mesmo que um grupo tenha 3 ou 6 estudantes. O teste pode dar falsa confiança precisamente na regra principal do algoritmo (grupos de 4 ou 5). Além disso, uma falha de `assert` não mostra a mensagem clara de uma asserção do JUnit. |
| **Decision** (corrigir ou não, e porquê) | Corrigir. A alteração é pequena (5 minutos, segundo o SonarQube), não mexe no código da aplicação e torna o teste fiável em qualquer ambiente. |
| **Action** (o que foi feito, PR n.º) | Substituir o `assert` por `assertTrue(tamanho == 4 \|\| tamanho == 5, ...)` do JUnit 5. Incluído no PR da S3-07 (Beatriz), n.º ___ *(preencher)*. Resultado esperado na análise 2: fiabilidade volta à nota A. |

Foi encontrado também, na revisão de código do PR P4, o tratamento de erros duplicado (`ApiExceptionHandler` e `ManipuladorErros`). O SonarQube não o deteta, porque o código não está repetido linha a linha; é tratado como melhoria 1 em `REGISTO_QUALIDADE.md`.

---

## 4. Antes e depois (tabela da ficha do SonarQube Cloud)

"Antes" é a primeira análise, sem alterar a lógica da aplicação (análise 0, secção 2.1). "Depois" é a análise 2.

| Indicador de qualidade | Antes | Depois | Interpretação / evidência |
|---|---|---|---|
| Problemas de código (manutenibilidade) | 0 | | |
| Fiabilidade / possíveis bugs | 0 | | |
| Segurança / hotspots | 0 / 0 | | |
| Linhas duplicadas (%) | 0,0 % | | |
| Cobertura de testes (%) | 74,4 % | | |
| Quality Gate | Not computed | | |

> Explicar porque algumas métricas mudaram e outras não. Por exemplo, entrou muito código novo no Sprint 3, por isso a cobertura pode descer ou subir conforme a quantidade de testes que o acompanhou.

---

## 5. Perguntas de reflexão da ficha

> Rascunhos para a equipa rever e ajustar com os resultados reais.

**1. Qual o problema mais importante para a manutenibilidade? Que alteração foi feita?**
O tratamento de erros duplicado (melhoria 1). Duas classes faziam o mesmo trabalho de maneiras diferentes, por isso qualquer mudança nas mensagens de erro tinha de ser feita em dois sítios. Juntámos tudo num único `ApiExceptionHandler`.

**2. Porque é que uma cobertura alta não garante que o projeto não tem defeitos?**
A cobertura só mede que linhas foram executadas durante os testes, e não se os testes verificaram o resultado certo. Um teste pode passar por uma linha sem confirmar nada. Além disso, há defeitos que só aparecem com combinações de dados que ninguém testou, ou na ligação entre componentes (por isso existem também os testes Postman).

**3. Qual a diferença entre a análise estática do SonarQube e os testes de desempenho com o JMeter?**
O SonarQube lê o código sem o executar e aponta problemas de estrutura, legibilidade, duplicação e possíveis bugs. O JMeter executa a aplicação a sério, com vários utilizadores ao mesmo tempo, e mede tempos de resposta, throughput e erros. Um encontra problemas no código; o outro, problemas de comportamento sob carga.

**4. Que benefício extra traz o método do GitHub Actions em relação a correr o scanner localmente?**
A análise corre num ambiente limpo e igual para todos, sem depender do computador de ninguém. Pode correr automaticamente a cada push na `main`, o que dá um histórico contínuo da qualidade, e o token fica guardado como *secret* do repositório em vez de estar no terminal de cada pessoa.
