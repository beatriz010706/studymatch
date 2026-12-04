# Modelo de Casos de Uso — StudyMatch

Modelo de casos de uso criado no Sprint 1 e **atualizado no Sprint 3** com a formação automática de grupos. Cobre as áreas obrigatórias do enunciado, as decisões da equipa (cold start híbrido e matching por score ponderado) e os casos de uso extra propostos pela equipa.

**Alterações no Sprint 3:** o UC07 e o UC08 foram reescritos de acordo com o que foi implementado (contexto com estudantes elegíveis e pontuação de grupos em vez de compatibilidade entre pares). Foram acrescentados o UC11 (gerar grupos), o UC12 (consultar gerações) e o UC13 (configurar os pesos do matching, a extensão da equipa). A coluna "Estado" indica o que está implementado na versão 1.0.0.

## 1. Atores

| Ator | Descrição |
|---|---|
| **Estudante** | Pessoa inscrita num curso. Preenche o seu perfil inicial e consulta o seu perfil. |
| **Docente / Coordenador** | Gere estudantes, percurso académico, competências e contextos de agrupamento. |
| **Sistema** | Executa cálculos automáticos (perfil, compatibilidade). |

## 2. Visão geral

| Código | Caso de uso | Área do enunciado | Ator principal | Estado (v1.0.0) |
|---|---|---|---|---|
| UC01 | Registar estudante | Identidade académica | Docente | Implementado (Sprint 2) |
| UC02 | Consultar e atualizar estudantes | Identidade académica | Docente | Implementado (Sprint 2) |
| UC03 | Registar percurso académico | Trajetória académica | Docente | Implementado (Sprint 2) |
| UC04 | Definir competências e associá-las a UCs | Competências | Docente | Parcial: competências e pesos definidos nos dados iniciais, só para consulta |
| UC05 | Consultar perfil do estudante | Perfil do estudante | Estudante / Docente | Implementado (Sprint 2) |
| UC06 | Preencher perfil inicial (cold start) | Cold start | Estudante | Implementado (Sprint 2), sem disponibilidade semanal |
| UC07 | Definir contexto de formação de grupos | Contexto de agrupamento | Docente | Implementado (Sprint 3) |
| UC08 | Avaliar a qualidade de um grupo | Núcleo do matching | Sistema | Implementado (Sprint 3) |
| UC09 | Consultar explicação do perfil *(extra)* | Valor acrescentado | Estudante / Docente | Implementado (Sprint 2) |
| UC10 | Importar estudantes e resultados por ficheiro CSV *(extra)* | Valor acrescentado | Docente | Não implementado (trabalho futuro) |
| UC11 | Gerar grupos automaticamente | Formação de grupos | Docente | Implementado (Sprint 3) |
| UC12 | Consultar gerações de grupos | Formação de grupos | Docente | Implementado (Sprint 3) |
| UC13 | Configurar os pesos do matching *(extra)* | Valor acrescentado | Docente | Implementado (Sprint 3) |

---

## UC01 — Registar estudante

**Objetivo:** criar a identidade de um estudante no contexto do seu curso.
**Ator principal:** Docente.

**Cenário principal**
1. O docente escolhe "Novo estudante".
2. Introduz número de aluno, nome, email, curso e ano curricular.
3. O sistema valida os dados.
4. O sistema guarda o estudante e cria um perfil académico vazio.
5. O sistema confirma o registo.

**Fluxos alternativos / exceção**
- 3a. Número de aluno já existente: o sistema rejeita e indica o conflito.
- 3b. Campo obrigatório em falta ou email inválido: o sistema indica o campo em erro.

**Regras de negócio**
- O número de aluno é único.
- Nome, número de aluno, curso e ano curricular são obrigatórios.
- O ano curricular está entre 1 e a duração do curso.

**Conceitos de domínio:** Estudante, Curso, PerfilAcademico.

---

## UC02 — Consultar e atualizar estudantes

**Objetivo:** ver os estudantes existentes e corrigir os seus dados.
**Ator principal:** Docente.

**Cenário principal**
1. O docente abre a lista de estudantes.
2. O sistema apresenta os estudantes registados.
3. O docente seleciona um estudante e edita os dados.
4. O sistema valida e guarda as alterações.

**Fluxos alternativos / exceção**
- 2a. Lista vazia: o sistema indica que não há estudantes registados.
- 4a. Alteração viola uma regra (ex.: número de aluno duplicado): o sistema rejeita a alteração.

**Regras de negócio**
- O número de aluno não pode ser alterado para um já existente.
- As alterações não apagam o percurso académico do estudante.

**Conceitos de domínio:** Estudante.

---

## UC03 — Registar percurso académico

**Objetivo:** registar as inscrições e os resultados de um estudante nas unidades curriculares.
**Ator principal:** Docente.

**Cenário principal**
1. O docente seleciona um estudante.
2. Escolhe a unidade curricular, o ano letivo e indica a inscrição.
3. Mais tarde, regista o resultado final (nota).
4. O sistema guarda a inscrição e o resultado.
5. O sistema atualiza o perfil do estudante (ver UC05).

**Fluxos alternativos / exceção**
- 3a. Nota fora do intervalo 0–20: o sistema rejeita.
- 2a. Estudante já inscrito na UC nesse ano letivo: o sistema rejeita a duplicação.
- 2b. Estudante repete a UC: o sistema regista uma **nova tentativa**, sem apagar as anteriores.

**Regras de negócio**
- Escala de notas de 0 a 20; aprovação com nota maior ou igual a 10.
- Cada tentativa fica registada (o histórico nunca é apagado).
- Para o perfil, considera-se a melhor nota aprovada de cada UC.
- Uma inscrição sem resultado ainda não contribui para o perfil.

**Conceitos de domínio:** Inscricao, UnidadeCurricular, Estudante, EstadoInscricao.

---

## UC04 — Definir competências e associá-las a unidades curriculares

**Objetivo:** definir que competências existem e como cada UC contribui para elas.
**Ator principal:** Docente (coordenador).

**Cenário principal**
1. O docente cria uma competência (nome e descrição).
2. Seleciona uma unidade curricular.
3. Associa a competência à UC, indicando o peso da contribuição.
4. O sistema guarda a associação.

**Fluxos alternativos / exceção**
- 3a. Peso fora do intervalo 0 a 1: o sistema rejeita.
- 3b. Associação já existente: o sistema atualiza o peso em vez de duplicar.

**Regras de negócio**
- Uma UC pode contribuir para várias competências e uma competência pode receber contributos de várias UCs.
- O peso da contribuição está entre 0 e 1.
- As competências são configuráveis, não estão fixas no código.

**Conceitos de domínio:** Competencia, UnidadeCurricular, ContribuicaoUC.

---

## UC05 — Consultar perfil do estudante

**Objetivo:** apresentar um resumo das competências do estudante, útil para a futura formação de grupos.
**Atores principais:** Estudante, Docente.

**Cenário principal**
1. O ator seleciona um estudante.
2. O sistema calcula o nível de cada competência a partir dos resultados académicos e da auto-declaração.
3. O sistema apresenta o perfil: nível, confiança e origem (académica ou auto-declarada) de cada competência.

**Fluxos alternativos / exceção**
- 2a. Sem resultados académicos: o perfil usa a informação do cold start (UC06).
- 2b. Competência sem qualquer informação: aparece como "desconhecida", com confiança zero.

**Regras de negócio**
- O nível de uma competência vem da média ponderada das notas das UCs associadas.
- A confiança aumenta com o número de evidências académicas.
- Quando há evidência académica, esta prevalece sobre a auto-declaração.

**Conceitos de domínio:** PerfilAcademico, NivelCompetencia, OrigemEvidencia.

---

## UC06 — Preencher perfil inicial (cold start)

**Objetivo:** construir um perfil útil para um estudante com pouco ou nenhum histórico.
**Ator principal:** Estudante.

**Cenário principal**
1. O estudante entra pela primeira vez no sistema.
2. O sistema obtém o contexto institucional: curso, ano curricular e UCs em que está inscrito.
3. O sistema apresenta um questionário curto: nível percebido (1 a 5) em cada competência e disponibilidade semanal.
4. O estudante responde e submete.
5. O sistema cria o perfil inicial, marcado com maturidade baixa.

**Fluxos alternativos / exceção**
- 4a. Questionário incompleto: as competências não respondidas ficam "desconhecidas".
- 2a. Estudante sem inscrições registadas: o perfil assenta apenas na auto-declaração.
- 4b. Valor fora de 1 a 5: o sistema rejeita a resposta.

**Regras de negócio**
- A auto-declaração tem confiança limitada, inferior à da evidência académica.
- À medida que surgem resultados académicos, o peso da auto-declaração diminui.
- O questionário pode ser atualizado pelo estudante.

**Conceitos de domínio:** AutoDeclaracao, Disponibilidade, PerfilAcademico (maturidade), Competencia.

---

## UC07 — Definir contexto de formação de grupos

**Objetivo:** descrever a situação em que um conjunto de grupos vai ser formado e quem pode entrar nos grupos.
**Ator principal:** Docente.

**Cenário principal**
1. O docente abre o separador "Grupos".
2. Dá um nome ao contexto (por exemplo, "Projeto de Qualidade de Software — Turma A").
3. Escolhe os estudantes elegíveis.
4. O sistema valida os dados.
5. O sistema guarda o contexto com o nome, os estudantes elegíveis e a data de criação.

**Fluxos alternativos / exceção**
- 4a. Nome vazio ou com mais de 120 caracteres: o sistema rejeita.
- 4b. Nenhum estudante escolhido: o sistema rejeita.
- 4c. Estudante repetido, com identificador inválido ou inexistente: o sistema rejeita e indica qual.

**Regras de negócio**
- Um estudante só pode aparecer uma vez em cada contexto.
- O contexto guarda a lista de estudantes elegíveis tal como estava no momento da criação.
- O tamanho dos grupos é fixo: 4 ou 5 estudantes (substitui o "tamanho alvo" previsto no Sprint 1).

**Conceitos de domínio:** ContextoGrupos, Estudante.

---

## UC08 — Avaliar a qualidade de um grupo

**Objetivo:** dar a cada grupo uma pontuação que mostra se é um bom grupo, usada para escolher entre distribuições possíveis.
**Ator principal:** Sistema (durante o UC11).

No Sprint 1 previa-se calcular a compatibilidade entre **pares** de estudantes. No Sprint 3 a equipa decidiu avaliar o **grupo inteiro**, porque o que interessa é a combinação de competências do grupo e não a afinidade entre dois estudantes.

**Cenário principal**
1. O sistema obtém, para cada membro do grupo, a média normalizada, os níveis de competência e se está em cold start (a partir do perfil do UC05).
2. Calcula a **cobertura**: a fração das competências em que pelo menos um membro tem nível igual ou superior ao limiar.
3. Calcula o **equilíbrio**: quão próxima está a média do grupo da média de todos os estudantes do contexto.
4. Calcula a **penalização** quando há mais de um estudante em cold start no grupo.
5. Combina os três valores com os pesos configurados e devolve a pontuação.

**Fluxos alternativos / exceção**
- 1a. Estudante sem notas: a média e as competências vêm da auto-declaração; sem auto-declaração, usa a média neutra 0,5.

**Regras de negócio**
- Pontuação = pesoCobertura × cobertura + pesoEquilibrio × equilíbrio − pesoColdStart × penalização.
- Pesos padrão: 0,5, 0,3 e 0,2; limiar de competência: 0,6.
- Um estudante está em cold start quando a maturidade do seu perfil é inferior a 0,2.

**Conceitos de domínio:** EstudanteParaMatching, PesosMatching, GrupoGerado.

---

## UC09 — Consultar explicação do perfil *(extra)*

**Objetivo:** mostrar como cada resultado e cada resposta do questionário contribuíram para o perfil.
**Atores principais:** Estudante, Docente.

**Cenário principal**
1. O ator abre o perfil de um estudante (UC05).
2. Escolhe "Porquê este valor?" numa competência.
3. O sistema lista as evidências usadas (UCs, notas, pesos, auto-declaração) e o respetivo contributo.

**Fluxos alternativos / exceção**
- 3a. Competência sem evidências: o sistema indica que não há informação.

**Regras de negócio**
- A explicação usa exatamente as mesmas evidências e pesos do cálculo do perfil.

**Conceitos de domínio:** NivelCompetencia, Inscricao, ContribuicaoUC, AutoDeclaracao.

**Justificação do valor:** a formação de grupos influencia a experiência e os resultados dos estudantes. Tornar o perfil explicável aumenta a confiança no sistema, permite ao estudante corrigir dados errados e ajuda o docente a justificar decisões. Responde à preocupação de **transparência**.

---

## UC10 — Importar estudantes e resultados por ficheiro CSV *(extra)*

**Objetivo:** carregar em lote estudantes e resultados académicos.
**Ator principal:** Docente.

**Cenário principal**
1. O docente escolhe "Importar" e seleciona um ficheiro CSV.
2. O sistema valida o ficheiro linha a linha.
3. O sistema cria ou atualiza os estudantes e as inscrições válidas.
4. O sistema apresenta um relatório: linhas importadas e linhas rejeitadas, com o motivo.

**Fluxos alternativos / exceção**
- 2a. Formato ou cabeçalhos inválidos: o sistema rejeita o ficheiro.
- 3a. Linha inválida (ex.: nota fora de 0–20): a linha é ignorada e registada no relatório; as restantes são importadas.

**Regras de negócio**
- A importação aplica as mesmas regras de validação do registo manual.
- Importar o mesmo ficheiro duas vezes não duplica dados.

**Conceitos de domínio:** Estudante, Inscricao, UnidadeCurricular.

**Justificação do valor:** introduzir manualmente centenas de estudantes e resultados é impraticável. A importação reflete a realidade da **gestão académica** (os dados já existem em sistemas institucionais) e torna o produto utilizável em contexto real.

---

## UC11 — Gerar grupos automaticamente

**Objetivo:** distribuir todos os estudantes elegíveis de um contexto por grupos de 4 ou 5.
**Ator principal:** Docente.

**Cenário principal**
1. O docente escolhe um contexto (UC07) e pede "Gerar grupos".
2. O sistema obtém o perfil atual de cada estudante elegível (UC05), já com o cold start aplicado.
3. O sistema calcula quantos grupos formar e o tamanho de cada um (por exemplo, 23 estudantes dão 5+5+5+4+4).
4. Distribui os estudantes pelos grupos e melhora a distribuição por trocas, mantendo só as que aumentam a pontuação global (UC08).
5. Guarda a geração (data, semente, pesos, grupos e membros).
6. Apresenta os grupos com os indicadores e a explicação de cada um.

**Fluxos alternativos / exceção**
- 3a. Número de estudantes sem distribuição válida em grupos de 4 ou 5 (menos de 4, 6, 7 ou 11): o sistema recusa com uma mensagem clara e não guarda nada.
- 1a. Contexto inexistente: o sistema indica que não existe.

**Regras de negócio**
- Cada estudante elegível fica em exatamente um grupo.
- Os grupos têm 4 ou 5 estudantes.
- Com a mesma semente, os mesmos dados e os mesmos pesos, o resultado é o mesmo (gerações reproduzíveis).
- Gerar outra vez não apaga as gerações anteriores.

**Conceitos de domínio:** ContextoGrupos, GeracaoGrupos, GrupoPersistido, MembroGrupo.

---

## UC12 — Consultar gerações de grupos

**Objetivo:** voltar a ver grupos gerados anteriormente.
**Ator principal:** Docente.

**Cenário principal**
1. O docente abre um contexto.
2. O sistema mostra o histórico de gerações (data, número de grupos e pontuação global).
3. O docente escolhe uma geração.
4. O sistema mostra os grupos dessa geração, tal como foram guardados.

**Fluxos alternativos / exceção**
- 2a. Contexto sem gerações: a lista aparece vazia.
- 3a. Geração inexistente: o sistema indica que não existe.

**Regras de negócio**
- Uma geração guardada não muda, mesmo que as notas dos estudantes mudem depois.

**Conceitos de domínio:** GeracaoGrupos, GrupoPersistido.

---

## UC13 — Configurar os pesos do matching *(extra)*

**Objetivo:** permitir ao docente decidir o que é mais importante num grupo, antes de gerar.
**Ator principal:** Docente.

**Cenário principal**
1. Antes de gerar grupos (UC11), o docente ajusta os pesos: cobertura de competências, equilíbrio de médias, penalização de cold start e limiar de competência.
2. O sistema usa esses pesos no cálculo da pontuação (UC08).
3. A geração guarda os pesos usados, para se perceber mais tarde porque saiu aquele resultado.

**Fluxos alternativos / exceção**
- 1a. Peso negativo, ou todos os pesos a 0: o sistema rejeita.
- 1b. O docente não altera nada: são usados os pesos padrão.

**Regras de negócio**
- Os pesos não podem ser negativos, e pelo menos um tem de ser maior do que 0.
- Os três pesos são relativos: o sistema normaliza-os para somarem 1, mantendo a proporção escolhida (por exemplo, 1 / 1 / 1 passa a 1/3 cada). Assim a pontuação de um grupo fica sempre entre 0 e 1.
- Cada geração guarda os pesos (já normalizados) e a semente com que foi feita.

**Conceitos de domínio:** PesosMatching, GeracaoGrupos.

**Justificação do valor:** cada docente e cada disciplina têm prioridades diferentes. Num projeto técnico pode interessar cobrir todas as competências; numa disciplina introdutória, ter grupos equilibrados. Com pesos configuráveis e o histórico de gerações, o docente experimenta várias opções, compara-as e escolhe, e o resultado continua explicável.
