# Cobertura de testes com JaCoCo — StudyMatch (Sprint 3)

Responsável: Diogo Garcia (Membro 4) · Issue S3-16

## 1. Configuração

O plugin **JaCoCo 0.8.16** está no `backend/pom.xml` (PR #86) e gera o relatório na fase `verify`:

```
cd backend
.\mvnw.cmd clean verify
```

Relatório: `backend/target/site/jacoco/index.html`, que se abre no browser. O mesmo relatório (`jacoco.xml`) é enviado para o SonarQube Cloud.

## 2. Resultados

Medição de 01/12/2026 na `main` (commit `daf6e3b`), depois do P4 e dos testes da S3-04 e da S3-05, e antes das melhorias da S3-07. Resultado do `mvnw clean verify`: **138 testes, 0 falhas**.

| Métrica | Valor | Onde ver |
|---|---|---|
| Line Coverage (total) | **77,5 %** (712 de 919 linhas; 207 por cobrir) | `index.html` → linha *Total*, coluna *Lines* (Missed/Lines) |
| Branch Coverage (total) | **78,8 %** (227 de 288 ramos; 61 por cobrir) | `index.html` → linha *Total*, coluna *Branches* |
| Instruction Coverage (referência) | 77 % (3380 de 4388 instruções) | `index.html` → coluna *Cov.* das instruções |

![Relatório JaCoCo — 01/12/2026](jacoco_cobertura.png)

Referência: no fim do Sprint 2, o SonarQube mostrava **74,4 %** de cobertura (análise de 28/11/2026). Na análise "antes" de 30/11 (`main` depois do P4, 124 testes), o JaCoCo dava **74,0 %** de linhas e **74,3 %** de ramos (`jacoco_antes.png`). Com os 14 testes novos da S3-04 e da S3-05, a cobertura subiu cerca de 3,5 pontos em linhas e 4,5 em ramos.

## 3. Cobertura por pacote

**Cobertura do código importante.** Foram analisados os pacotes `pt.studymatch.service` (perfil e cold start), `pt.studymatch.grupos` (matching), `pt.studymatch.grupos.servico` e `pt.studymatch.grupos.perfis`. O limite usado é 70 %.

| Pacote | Linhas | Ramos | Precisa de mais testes? Porquê |
|---|---|---|---|
| `pt.studymatch.grupos` | 96,4 % (185/192) | 83 % | Não. É o algoritmo de matching (tamanhos, serpentina, trocas e pontuação) e está quase todo coberto por testes unitários puros (`GeradorGruposTest`, `CalculadoraTamanhosGruposTest`, `PontuacaoGrupoTest`, `GrupoGeradoTest`). |
| `pt.studymatch.grupos.servico` | 85,8 % (109/127) | 74 % | Não, para já. O `ServicoGruposTest` cobre criar contexto, gerar e consultar, incluindo os erros de validação. Os ramos por cobrir são sobretudo combinações raras de pesos inválidos. |
| `pt.studymatch.grupos.perfis` | **34,0 %** (18/53) | **42 %** | **Sim.** Está abaixo dos 70 %. O `AdaptadorPerfisSprint2Test` testa bem a conversão pura (`converter`: aluno com notas, cold start puro, sem dados e limiar de maturidade), mas os métodos que leem da base de dados (`obterParaMatching`, `filtrarInexistentes` e `notasLancadas`) não têm testes JUnit; só são exercitados pela coleção Postman e pelo JMeter. A melhoria R2 da S3-07 reescreve precisamente esta parte e traz o `AdaptadorPerfisSprint2DesempenhoTest`, por isso a cobertura deve subir na medição "depois". |
| `pt.studymatch.service` | 87,0 % (188/216) | 88 % | Não. Perfil, cálculo académico e cold start (`CombinadorColdStart`) estão bem testados desde o Sprint 2. |

Outros pacotes com cobertura baixa, e porquê:

| Pacote | Linhas | Explicação |
|---|---|---|
| `pt.studymatch.controller` | 14,3 % (6/42) | Controllers REST do Sprint 2, testados pela coleção Postman e não pelo JUnit. |
| `pt.studymatch.grupos.web` | 6,3 % (1/16) | `ControladorGrupos` e `ManipuladorErros`, também testados pelo Postman. A S3-07 acrescenta o `ControladorGruposTest`. |
| `pt.studymatch.config` | 44,4 % (32/72) | Dados de demonstração (`DadosDemonstracao`). Estava a 0 % e subiu com o `DadosDemonstracaoTest` da S3-04. |

## 4. Interpretação

A cobertura do código mais importante é boa: o algoritmo de matching (`grupos`) tem 96 % das linhas cobertas e o perfil com cold start (`service`) 87 %, sempre com testes unitários que verificam resultados concretos e não apenas passam pelas linhas. O ponto fraco é a ligação ao Sprint 2 (`grupos.perfis`, 34 %): a parte de cálculo está testada, mas a parte que lê da base de dados não, e é também a parte que a melhoria R2 vai alterar, por isso fica coberta pelo teste novo dessa melhoria. Os controllers aparecem com pouca cobertura porque são testados pela coleção Postman (testes de API) e não pelo JUnit, e o JaCoCo só mede os testes JUnit. Por isso, a cobertura total (77,5 % de linhas) subestima um pouco o que é realmente testado no projeto.
