# Métrica escolhida pela equipa — StudyMatch (Sprint 3)

Responsável: Diogo Garcia (Membro 4) · Issue S3-19

## Número de testes automáticos

**Porque é útil:** o enunciado pede que os testes do Sprint 2 continuem a funcionar como testes de regressão. Contar os testes em cada fase mostra que o código novo veio acompanhado de testes e que nenhum teste antigo foi apagado.

| Momento | Commit | Testes JUnit | Asserções Postman |
|---|---|---|---|
| Fim do Sprint 2 | — | 84 | — |
| Depois do P1 (núcleo de grupos) | `b4f4d8e` | 110 | — |
| Depois do P3 (serviço e adaptador) | `4a98db2` | 124 | — |
| Depois do P4 (endpoints e dados demo), análise "antes" | `e6774c8` | 124 | — |
| Depois da S3-04, S3-05 e S3-12 (testes, extensão e coleção Postman), 01/12 | `daf6e3b` | 138 | 84 |
| Depois das melhorias (S3-07 R1 e R2, S3-25 e correção de segurança S3-14), 05/12 | `5047727` | 152 | 84 |

Valores de JUnit obtidos com `mvnw clean verify` (linha `Tests run:` a seguir a `Results:`) em cada commit, todos com 0 falhas. As asserções Postman são os blocos `pm.test` da coleção `postman/StudyMatch.postman_collection.json`.

## Como contar

- **JUnit:** dentro de `backend`, `.\mvnw.cmd clean verify` → linha `Tests run:` a seguir a `Results:`.
- **Postman:** correr a coleção (`postman/`) → número de *assertions* no resumo do Runner ou do Newman.

## Interpretação

O número de testes JUnit cresceu sempre com o código novo: de 84 no fim do Sprint 2 para 138 (+54, +64 %), e cada etapa importante da formação de grupos (núcleo, serviço, extensão) trouxe os seus testes. Nenhum teste antigo foi removido: os 84 testes do Sprint 2 continuam a correr e a passar em todas as medições, e funcionam como testes de regressão (confirmado com `git diff --diff-filter=DM c74245e 5047727 -- backend/src/test`: nenhum ficheiro de teste do Sprint 2 foi apagado nem alterado). O P4 (endpoints) não acrescentou testes JUnit, porque os endpoints são testados pela coleção Postman, que entrou mais tarde com 84 asserções automáticas. As melhorias finais também vieram acompanhadas de testes: mais 14 testes JUnit (138 → 152), entre eles o `ControladorGruposTest` (respostas de erro da API), o `AdaptadorPerfisSprint2DesempenhoTest` (garante que os dados comuns são lidos uma só vez) e o `CabecalhosSegurancaFiltroTest` (cabeçalhos de segurança). No total, o projeto passou de 84 para 152 testes JUnit (+81 %), todos a passar, mais 84 asserções Postman.
