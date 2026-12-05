# Testes de desempenho com Apache JMeter

Responsável: Diogo Garcia (Membro 4)

## 1. Operação escolhida e porquê

Foi escolhida a **geração de grupos** (`POST /api/contextos-grupos/{id}/geracoes`), seguida da consulta da geração criada (`GET /api/geracoes/{idGeracao}`).

A geração de grupos é a operação mais pesada do StudyMatch. Num só pedido, o backend:
1. calcula o perfil de cada estudante do contexto (notas, contribuições das UCs e auto-declaração);
2. corre o algoritmo de matching (serpentina e até 2000 tentativas de troca);
3. guarda a geração, os grupos e os membros na base de dados.

É também a operação que um professor faria várias vezes seguidas, a experimentar pesos diferentes. Se houver um problema de desempenho, é aqui que aparece primeiro. A consulta (`GET`) foi incluída para comparar uma operação de leitura com uma de escrita e cálculo.

## 2. Ambiente e dados

| Item | Valor |
|---|---|
| Máquina | Portátil com Intel Core i5-5200U a 2,20 GHz (2 núcleos, 4 threads), 16 GB de RAM, Windows 10 Pro |
| Backend | `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2,demo"`, com base H2 em memória. Reiniciado antes de cada execução do `executar_jmeter.ps1` (a baseline e a carga correm seguidas, no mesmo arranque) |
| Dados | 23 estudantes (18 com notas e 5 em cold start), num contexto criado por `criar_contexto.ps1` |
| JMeter | 5.6.3, em modo sem interface (`-n`). Java 21, Python 3.14 (para o `calcular_metricas.py`) |
| Plano | `StudyMatch_Geracao.jmx` (parâmetros `threads`, `rampup`, `loops` e `contextoId`) |
| Data da medição "antes" | 30/11/2026, `main` no commit `e6774c8` (depois do P4, antes da melhoria R2) |

## 3. Configuração dos testes

| Teste | Utilizadores virtuais | Ramp-up | Iterações por utilizador | Total de pedidos |
|---|---|---|---|---|
| **Baseline** | 1 | 1 s | 50 | 50 POST + 50 GET |
| **Carga** | 20 | 10 s | 25 | 500 POST + 500 GET |

## 4. Como correr

1. Instalar o JMeter (https://jmeter.apache.org/download_jmeter.cgi, ficheiro `.zip` dos *Binaries*) e descompactar, por exemplo, em `C:\apache-jmeter-5.6.3`.
2. Arrancar o backend com o perfil `demo` (ver a secção 2).
3. Dentro da pasta `performance`, no PowerShell:
   ```
   .\criar_contexto.ps1
   .\executar_jmeter.ps1 -ContextoId <id que apareceu> -JMeter "C:\apache-jmeter-5.6.3\bin\jmeter.bat"
   ```
4. Os resultados ficam em `resultados\antes\`: os ficheiros `.jtl`, os relatórios HTML (`relatorio_baseline\index.html` e `relatorio_carga\index.html`) e o `metricas.txt`.
5. Abrir o `index.html` de cada relatório e tirar prints da tabela **Statistics**.

## 5. Resultados

Valores calculados pelo `calcular_metricas.py` a partir dos ficheiros `.jtl` (`resultados/antes/metricas.txt`). Em 1100 pedidos não houve nenhum erro.

| Métrica (POST gerar grupos) | Baseline | Carga | Variação |
|---|---|---|---|
| Tempo médio (ms) | 161,0 | 441,1 | +174 % (×2,7) |
| Mediana (ms) | 123,5 | 389,0 | +215 % (×3,1) |
| p95 (ms) | 341 | 991 | +191 % (×2,9) |
| Throughput (pedidos/s) | 5,73 | 22,01 | +284 % (×3,8) |
| Taxa de erro (%) | 0,00 | 0,00 | sem alteração |

| Métrica (GET consultar geração) | Baseline | Carga | Variação |
|---|---|---|---|
| Tempo médio (ms) | 9,1 | 93,7 | +930 % (×10,3) |
| Mediana (ms) | 7,0 | 68,0 | +871 % (×9,7) |
| p95 (ms) | 18 | 271 | +1406 % (×15,1) |
| Throughput (pedidos/s) | 6,51 | 22,37 | +244 % (×3,4) |
| Taxa de erro (%) | 0,00 | 0,00 | sem alteração |

Duração: a baseline levou 9 s e o teste de carga 23 s.

**Nota sobre o p95.** O dashboard HTML do JMeter mostra valores de p95 um pouco diferentes (POST: 446,75 ms na baseline e 1015,70 ms na carga), porque calcula os percentis por interpolação, enquanto o `calcular_metricas.py` usa o método *nearest rank* (o valor real da amostra nessa posição). A diferença é maior na baseline porque só há 50 amostras. As médias, medianas, throughput e erros coincidem. Nas comparações usamos sempre os valores do script, calculados da mesma forma no "antes" e no "depois". Tempos máximos: 935 ms na baseline e 3068 ms na carga.

![Relatório JMeter — baseline (Statistics)](prints/jmeter_antes_baseline.png)
![Relatório JMeter — carga (Statistics)](prints/jmeter_antes_carga.png)

## 6. Interpretação

**O POST é muito mais lento do que o GET.** Na baseline, gerar grupos demora em média 161 ms e consultar uma geração 9 ms, ou seja, cerca de 18 vezes mais. No POST o backend calcula o perfil dos 23 estudantes (com leituras à base de dados para cada um), corre o algoritmo (serpentina e até 2000 trocas, recalculando a pontuação global em cada uma) e grava a geração, os 5 grupos e os 23 membros. O GET só lê uma geração já guardada.

**Com 20 utilizadores, o servidor ficou perto do limite.** O número de utilizadores aumentou 20 vezes, mas o throughput do POST só aumentou 3,8 vezes (de 5,7 para 22 pedidos/s). A partir daí os pedidos ficam à espera uns dos outros, e por isso cada um demora mais: a média passou de 161 para 441 ms e o p95 de 341 para 991 ms. A máquina de teste tem apenas 2 núcleos (4 threads), o que limita quantos cálculos de grupos podem correr ao mesmo tempo.

**O atraso foi geral, e não só nalguns pedidos.** No POST, a média e o p95 cresceram quase na mesma proporção (×2,7 e ×2,9) e o p95 ficou sempre perto do dobro da média. Isto indica uma fila que atrasa todos os pedidos de forma parecida, e não alguns pedidos isolados muito lentos.

**O GET foi o mais afetado em proporção.** Apesar de ser leve, a média subiu 10 vezes (9 → 94 ms) e o p95 15 vezes (18 → 271 ms). Os GET ficam à espera atrás dos POST pesados, que ocupam o CPU e as ligações à base de dados.

**Não houve erros** (0 % nos 1100 pedidos), por isso, com esta carga, o sistema fica mais lento mas continua a responder corretamente. O tempo máximo da baseline (935 ms) corresponde ao arranque a frio (primeiros pedidos, antes de o Java otimizar o código), e é por isso que usamos a mediana e o p95, e não o máximo, para comparar.

**Problema encontrado nos scripts.** No Windows PowerShell 5.1, o `criar_contexto.ps1` contava apenas 1 estudante, porque o `Invoke-RestMethod` devolve a lista JSON como um único objeto. O script foi corrigido (guardar a resposta numa variável e enumerá-la) e gravado em UTF-8 com BOM para os acentos aparecerem bem. O `executar_jmeter.ps1` passou a gravar o `metricas.txt` em UTF-8.

## 7. Melhoria de desempenho (antes → depois)

Depois de medida a baseline, a geração de grupos foi otimizada (PR da Bia, *R2*). Antes, o cálculo dos perfis lia as contribuições das UCs e as competências uma vez **por estudante**; depois, passou a ler esses dados **uma vez por geração**.

Para medir o efeito, o mesmo teste foi repetido a 05/12/2026, depois do merge da S3-07 PR2 (#105), na mesma máquina, com o backend reiniciado e os mesmos parâmetros:

```
.\criar_contexto.ps1
.\executar_jmeter.ps1 -ContextoId 1 -Nome "depois_R2" -JMeter "C:\apache-jmeter-5.6.3\bin\jmeter.bat"
```

Resultados completos em `resultados/depois_R2/metricas.txt`. (Nos ficheiros `.jtl` desta medição as horas aparecem com data de 04/12, porque o relógio da máquina estava atrasado um dia; a medição foi feita a 05/12.) Também não houve erros (0 % em 1100 pedidos).

| POST gerar grupos (teste de carga) | Antes da R2 | Depois da R2 | Variação |
|---|---|---|---|
| Tempo médio (ms) | 441,1 | 182,7 | −59 % |
| Mediana (ms) | 389,0 | 166,0 | −57 % |
| p95 (ms) | 991 | 321 | −68 % |
| Throughput (pedidos/s) | 22,01 | 38,93 | +77 % |
| Taxa de erro (%) | 0,00 | 0,00 | sem alteração |

| POST gerar grupos (baseline, 1 utilizador) | Antes da R2 | Depois da R2 | Variação |
|---|---|---|---|
| Tempo médio (ms) | 161,0 | 76,3 | −53 % |
| Mediana (ms) | 123,5 | 59,5 | −52 % |
| p95 (ms) | 341 | 174 | −49 % |
| Throughput (pedidos/s) | 5,73 | 11,47 | +100 % |

| GET consultar geração (teste de carga) | Antes da R2 | Depois da R2 | Variação |
|---|---|---|---|
| Tempo médio (ms) | 93,7 | 10,1 | −89 % |
| p95 (ms) | 271 | 33 | −88 % |
| Throughput (pedidos/s) | 22,37 | 39,48 | +76 % |

Duração do teste de carga: 23 s antes e 13 s depois.

![Relatório JMeter depois da R2 — baseline (Statistics)](prints/jmeter_depois_baseline.png)
![Relatório JMeter depois da R2 — carga (Statistics)](prints/jmeter_depois_carga.png)

**Interpretação.** A melhoria teve um efeito grande, maior do que esperávamos com apenas 23 estudantes. Mesmo com um só utilizador, gerar grupos passou de 161 para 76 ms (cerca de metade), o que mostra que a maior parte do tempo do POST não era o algoritmo de trocas, mas sim as leituras repetidas à base de dados: antes, para cada um dos 23 estudantes, eram feitas 6 consultas (confirmar que o estudante existe, ler as inscrições duas vezes, ler as auto-declarações e ler as tabelas inteiras das contribuições das UCs e das competências), ou seja, cerca de 138 consultas por geração; agora as contribuições e as competências são lidas uma única vez e cada estudante só precisa de 2 consultas (inscrições e auto-declarações), cerca de 48 por geração.

Com 20 utilizadores o ganho é ainda maior (média −59 %, p95 −68 %) e o throughput subiu 77 %, porque cada POST ocupa a base de dados e o CPU durante menos tempo e a fila de pedidos à espera diminui. O efeito vê-se também no GET, que não foi alterado: o tempo médio desceu de 94 para 10 ms, porque deixou de ficar à espera atrás de POST pesados. O p95 do POST com carga (321 ms) ficou até abaixo do p95 da baseline antes da melhoria (341 ms).

**Limitações da comparação.** As duas medições foram feitas em dias diferentes, na mesma máquina e com os mesmos dados, e cada uma foi corrida uma vez. Entre as duas entraram também a S3-07 PR1 (tratamento de erros) e a S3-25 (normalização dos pesos), mas nenhuma delas mexe nas leituras à base de dados nem no ciclo de trocas, por isso a diferença deve-se sobretudo à R2. O ganho deve crescer com o número de estudantes, porque o número de leituras evitadas aumenta com cada estudante do contexto.
