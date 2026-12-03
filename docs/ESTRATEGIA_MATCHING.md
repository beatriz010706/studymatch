# Estratégia de matching do StudyMatch

Decisão da equipa: **score ponderado com regras explícitas**.

## Que características são usadas
Tudo vem do **perfil do estudante do Sprint 2** (o mesmo que `GET /api/estudantes/{id}/perfil` devolve), convertido pelo `AdaptadorPerfisSprint2`:

- **Competências** de cada estudante (PROG, BD, WEB, ALG, ES): nível do perfil (0 a 100) dividido por 100. As competências sem informação não entram. Uma competência conta como "coberta" num grupo se algum membro tiver nível igual ou superior ao limiar (por omissão, 0,6).
- **Média académica normalizada** (0 a 1): média das notas a dividir por 20. Um estudante sem notas usa a média dos níveis que ele próprio declarou no questionário; sem notas nem questionário, usa o valor neutro 0,5.
- **Se o estudante está em cold start:** maturidade do perfil inferior a 0,2, ou seja, com notas em menos de 3 UCs. O perfil destes estudantes é sobretudo estimado pela auto-declaração, por isso é menos fiável.

## Como influenciam o resultado
Pontuação de um grupo = `pesoCobertura × cobertura + pesoEquilibrio × equilíbrio − pesoColdStart × penalização`
- **Cobertura**: fração das competências do contexto presentes no grupo (favorece competências complementares).
- **Equilíbrio**: `1 − |média do grupo − média global|` (grupos comparáveis entre si).
- **Penalização**: sobe quando há mais de um estudante cold start no mesmo grupo, porque perfis estimados são menos fiáveis e convém espalhá-los.
- Pesos padrão: 0,5 / 0,3 / 0,2 — configuráveis em cada geração.

## O que torna um grupo adequado
Tem 4 ou 5 estudantes, cobre muitas competências, tem média próxima da global e no máximo um estudante cold start.

## Como se combinam os critérios (algoritmo)
1. Validar a lista (sem duplicados) e calcular os tamanhos (menor nº de grupos possível; ex. 23 → 5+5+5+4+4).
2. Distribuição inicial em **serpentina** por média (os melhores e os mais fracos ficam repartidos).
3. **Melhoria local**: trocas aleatórias (semente fixa) entre dois grupos, mantidas só se a pontuação global subir (máx. 2000 tentativas).
4. Cada grupo guarda indicadores e um texto de explicação.

## Regras e casos limite
- Todos os estudantes são colocados, cada um em exatamente um grupo.
- Configurações impossíveis (0–3, 6, 7, 11 estudantes) → `ConfiguracaoImpossivelException` → HTTP 422.
- Mesma lista + mesma semente = mesmos grupos (reprodutível, útil para demonstração).

## Limitações (assumir na demo)
- É uma heurística: não garante o ótimo global.
- Os pesos são escolhidos pelo utilizador e não são aprendidos.
- O tamanho dos grupos é fixo (4 ou 5).

## Onde está no código
| Parte | Classe |
|---|---|
| Tamanhos dos grupos | `grupos/CalculadoraTamanhosGrupos` |
| Algoritmo e pontuação | `grupos/GeradorGrupos` |
| Pesos | `grupos/PesosMatching` |
| Ligação ao perfil do Sprint 2 | `grupos/perfis/AdaptadorPerfisSprint2` |
| Testes | `CalculadoraTamanhosGruposTest`, `GeradorGruposTest`, `AdaptadorPerfisSprint2Test`, `ServicoGruposTest` |
