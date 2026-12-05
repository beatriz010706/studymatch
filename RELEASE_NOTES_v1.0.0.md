# StudyMatch v1.0.0

Versão final do StudyMatch, entregue no fim do Sprint 3 (Qualidade de Software, UPT, 2026/2027).

## O que faz

- **Perfil do estudante** por competência, calculado a partir das notas, com explicação de cada valor.
- **Cold start:** estudantes sem histórico respondem a um questionário de auto-declaração, que vai perdendo peso à medida que surgem notas.
- **Formação automática de grupos** de 4 ou 5 estudantes num contexto (turma, projeto, etc.). Os números sem solução (6, 7, 11 ou menos de 4) são recusados com uma mensagem clara.
- **Estratégia de matching** que combina cobertura de competências, equilíbrio das médias e distribuição dos estudantes em cold start (`docs/ESTRATEGIA_MATCHING.md`).
- **Funcionalidade própria da equipa:** pesos do matching configuráveis, explicação de cada grupo, histórico de gerações e gerações reproduzíveis com uma semente.

## Melhorias de qualidade

Valores de `docs/qualidade/REGISTO_QUALIDADE.md` e de `performance/LEIAME.md`. Entre o fim do Sprint 2 e esta versão, a cobertura de linhas subiu de 74,0 % para 81,4 %, os testes JUnit passaram de 84 para 152 (mais 84 asserções na coleção Postman) e o Quality Gate do SonarQube passou de *Failed* para *Passed*.

1. **Tratamento de erros unificado (manutenibilidade).** Problema: dois tratadores de erros sobrepostos, com formatos diferentes e uma classe de exceção duplicada. Modificação: um único `ApiExceptionHandler`. Verificação: `ControladorGruposTest` (6 testes) e a coleção Postman continuam a passar; o SonarQube ficou com 0 problemas e fiabilidade A.
2. **Acesso à base de dados na geração de grupos (eficiência).** Problema: os mesmos dados eram lidos uma vez por estudante. Modificação: leitura única por geração. Verificação: JMeter antes e depois, com 20 utilizadores (tempo médio 441 ms → 183 ms, p95 991 ms → 321 ms, 22,0 → 38,9 pedidos/s), e o teste `AdaptadorPerfisSprint2DesempenhoTest`.
3. **Cabeçalhos de segurança (segurança).** Problema: alerta do OWASP ZAP. Modificação: `CabecalhosSegurancaFiltro`. Verificação: teste `CabecalhosSegurancaFiltroTest`, as 84 asserções Postman passam (antes falhavam 4) e uma nova análise com o ZAP à API terminou com 0 alertas.

## Limitações conhecidas

- A API não tem autenticação nem perfis de utilizador: qualquer cliente pode consultar qualquer estudante ou geração.
- Não é possível formar grupos com 6, 7 ou 11 estudantes, nem com menos de 4, respeitando grupos de 4 ou 5. A API responde com o erro 422.
- O tamanho dos grupos é fixo (4 ou 5).
- Os perfis são calculados a cada pedido. Com turmas muito grandes, a geração de grupos fica mais lenta (ver os resultados do JMeter).

## Como executar

Instruções completas no `README.md`. Em resumo:

```
cd backend
.\mvnw.cmd clean test package
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2file,demo"

cd frontend
npm install
npm run dev
```

Abrir http://localhost:5173.
