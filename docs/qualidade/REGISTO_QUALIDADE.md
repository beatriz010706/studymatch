# Registo de qualidade e melhorias — StudyMatch (Sprint 3)

Responsável: Diogo Garcia (Membro 4) · Issue S3-20

Documento-resumo das secções 9, 10 e 11 do enunciado. Os detalhes estão em:

| Tema | Documento |
|---|---|
| Cobertura (JaCoCo) | `COBERTURA_JACOCO.md` |
| Análise estática (SonarQube Cloud), antes e depois | `SONARQUBE.md` |
| Métrica da equipa | `METRICA_EQUIPA.md` |
| Desempenho (JMeter) | `../../performance/LEIAME.md` |
| Segurança (ZAP e testes manuais) | `../../seguranca/ANALISE_ZAP.md` e `../../seguranca/TESTES_MANUAIS.md` |

---

## 1. Resumo de qualidade (secção 10 do enunciado)

Valores finais da versão entregue (`main`, commit `5047727`, 05/12/2026), com a comparação com a análise "antes" (30/11/2026, commit `e6774c8`, depois da formação de grupos e antes das melhorias).

| Métrica | Resultado (antes → depois) | Interpretação |
|---|---|---|
| Line Coverage | 74,0 % → **81,4 %** (759 de 933 linhas) | Subiu com os testes da S3-04, S3-05, S3-07 e S3-14. O código mais importante está bem coberto: algoritmo de matching 96 %, perfil e cold start 87 %, ligação ao Sprint 2 (`grupos.perfis`) 34 % → 75 %. Os controllers têm menos cobertura JUnit porque são testados pela coleção Postman. |
| Branch Coverage | 74,3 % → **80,8 %** (236 de 292 ramos) | Acompanha a cobertura de linhas. No código novo do Sprint 3, o SonarQube mede 86,2 % de cobertura (exigido ≥ 80 %). |
| Cyclomatic Complexity | 389 → **389** | Igual. As classes mais complexas são o `GeradorGrupos` e o `ServicoGrupos` (44 cada); o método mais complexo é o `distribuirEmSerpentina` (10), aceitável por ser o núcleo do algoritmo, isolado e bem testado. |
| Duplicated Lines | 0,0 % → **0,0 %** | Sem código duplicado em nenhuma análise. |
| Maintainability Issues | 0 → **0** (nota A) | Nenhum problema de manutenibilidade. O único problema do SonarQube era de fiabilidade (`assert` num teste: nota D) e foi corrigido; o Quality Gate passou de *Failed* para *Passed*. |
| Testes automáticos (métrica da equipa) | 124 → **152** testes JUnit, **84** asserções Postman | De 84 testes no fim do Sprint 2 para 152 (+81 %), todos a passar e sem nenhum teste do Sprint 2 removido ou alterado (testes de regressão). |

---

## 2. Melhorias realizadas (secção 11)

### Melhoria 1 — Tratamento de erros duplicado (design / manutenibilidade)

| Passo | Texto |
|---|---|
| **Problema** | A API tinha dois tratadores de erros: o `ApiExceptionHandler` do Sprint 2 e o `ManipuladorErros` dos grupos. Ambos apanhavam `IllegalArgumentException`, devolviam os erros em formatos diferentes (`{ "erro" }` e `{ "estado", "erro", "mensagem", "momento" }`) e havia duas classes `RecursoNaoEncontradoException` com o mesmo nome em pacotes diferentes. |
| **Evidência** | Revisão de código do PR P4. Com dois `@RestControllerAdvice` a tratar a mesma exceção, não fica claro qual dos dois responde. O frontend tinha de saber ler dois formatos. O SonarQube não detetou este problema (não é código copiado linha a linha); o problema que detetou foi um `assert` do Java num teste, que punha a fiabilidade em D (`SONARQUBE.md`, secção 3) e que foi corrigido no mesmo PR. |
| **Modificação** | PR #103 da Bia (Issue S3-07): um único `ApiExceptionHandler` para toda a API, com o formato `{ "erro": "mensagem" }`; acrescenta o erro 422 e mensagens claras para JSON malformado e identificadores inválidos. Removidos `ManipuladorErros`, `ErroResposta` e a exceção duplicada. |
| **Verificação** | Novo teste `ControladorGruposTest` (6 testes: 201, 400, 422, 404, id não numérico e JSON malformado); os 152 testes JUnit e as 84 asserções Postman passam. Nova análise no SonarQube (`SONARQUBE.md`, secção 4): 0 problemas, fiabilidade A e Quality Gate *Passed*. A cobertura do pacote `grupos.web` passou de 6 % para 50 %. |

### Melhoria 2 — Leituras repetidas na geração de grupos (eficiência)

| Passo | Texto |
|---|---|
| **Problema** | Para cada estudante do contexto, o cálculo do perfil voltava a ler da base de dados todas as contribuições das UCs e todas as competências, que são iguais para todos. Com 23 estudantes, isto dava 23 leituras repetidas de cada tabela por geração. |
| **Evidência** | Teste de carga do JMeter antes da alteração (20 utilizadores): tempo médio 441 ms, p95 991 ms e 22,0 pedidos/s no `POST gerar grupos`; mesmo com 1 utilizador, o POST demorava 161 ms, 18 vezes mais do que a consulta (`performance/LEIAME.md`, secções 5 e 6). Na leitura do código: cerca de 6 consultas à base de dados por estudante, ou seja, cerca de 138 por geração. |
| **Modificação** | PR #103 da Bia (Issue S3-07): o `AdaptadorPerfisSprint2` passa a ler esses dados uma vez por geração e reutiliza o cálculo puro `PerfilService.montarPerfil`. |
| **Verificação** | Novo teste `AdaptadorPerfisSprint2DesempenhoTest` (confirma uma única leitura para 3 estudantes); todos os testes continuam a passar. JMeter repetido a 05/12 com os mesmos parâmetros (20 utilizadores): tempo médio **183 ms** (−59 %), p95 **321 ms** (−68 %) e **38,9 pedidos/s** (+77 %), sem erros. Com 1 utilizador: 161 → 76 ms (−53 %) (`performance/LEIAME.md`, secção 7). |

### Melhoria 3 — Cabeçalhos de segurança (segurança)

| Passo | Texto |
|---|---|
| **Problema** | As respostas da API não tinham cabeçalhos de segurança, em particular o `X-Content-Type-Options`. Como a API devolve texto escrito pelos utilizadores (por exemplo, nomes de estudantes), um browser podia interpretar uma resposta como HTML e executar um `<script>` guardado. |
| **Evidência** | Análise com o OWASP ZAP a 04/12/2026: alerta *X-Content-Type-Options Header Missing* (risco baixo, CWE-693), o único na API. O teste manual S1 confirmou que um nome com `<script>` é guardado tal e qual. As 4 asserções Postman da pasta "Segurança — cabeçalhos" falhavam. |
| **Modificação** | PR #112 da Inês (Issue S3-14): filtro `CabecalhosSegurancaFiltro` que acrescenta a todas as respostas `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Content-Security-Policy`, `Cache-Control: no-store` e `Referrer-Policy: no-referrer`. |
| **Verificação** | Novo teste `CabecalhosSegurancaFiltroTest`; as 84 asserções Postman passam (antes falhavam 4); nova análise do ZAP à API com 0 alertas. O SonarQube continua com 0 vulnerabilidades e 0 *hotspots*. Detalhes em `seguranca/ANALISE_ZAP.md`, secção 3. |

---

## 3. Conclusão

Entre o fim do Sprint 2 e a versão 1.0.0, o projeto ganhou o módulo de formação de grupos e, apesar de ter entrado muito código novo, a qualidade melhorou de forma mensurável. A cobertura de linhas subiu de 74 % para 81 %, o número de testes JUnit passou de 84 para 152 (sem perder nenhum teste antigo) e o Quality Gate do SonarQube, que falhou na análise "antes" por causa da fiabilidade e da cobertura do código novo, passou na análise final. As três melhorias têm evidência antes e depois: um único formato de erro na API (melhoria 1), uma geração de grupos cerca de duas vezes mais rápida e com o dobro da capacidade com 20 utilizadores (melhoria 2) e os cabeçalhos de segurança em falta corrigidos (melhoria 3). A manutenibilidade, a duplicação, a segurança na análise estática e a complexidade não mudaram, porque já estavam no melhor valor possível ou porque as melhorias não tocaram no algoritmo. Como próximos passos, a equipa: (1) passaria a correr a análise SonarQube automaticamente no GitHub Actions a cada push, depois de configurar o *secret* `SONAR_TOKEN`; (2) repetiria os testes de desempenho com mais estudantes por contexto e várias execuções, para confirmar como o ganho escala; (3) acrescentaria autenticação, que ficou fora deste sprint e é a principal limitação de segurança conhecida.
