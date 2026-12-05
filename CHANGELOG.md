# Changelog

Alterações relevantes do StudyMatch, da versão mais recente para a mais antiga.
O formato segue a ideia do [Keep a Changelog](https://keepachangelog.com/pt-PT/1.1.0/).

## [1.0.0] - 2026-12-06 (Sprint 3)

### Adicionado
- Contextos de formação de grupos: nome, estudantes elegíveis e data de criação.
- Formação automática de grupos de 4 ou 5 estudantes (por exemplo, 23 estudantes dão 5+5+5+4+4).
- Estratégia de matching que combina cobertura de competências, equilíbrio das médias e distribuição dos estudantes em cold start.
- Grupos guardados na base de dados, com histórico de gerações por contexto e consulta de gerações anteriores.
- Explicação de cada grupo (cobertura, média, número de estudantes em cold start e pontuação).
- Pesos do matching configuráveis no ecrã e gerações reproduzíveis através de uma semente.
- Separador **Grupos** no frontend.
- Dados de demonstração com 23 estudantes (perfil `demo`).
- Coleção Postman com testes automáticos (5 testes do enunciado e testes de segurança).
- Plano de testes de desempenho com JMeter (baseline e carga).
- Cobertura de testes com JaCoCo e análise estática com SonarQube Cloud.

### Alterado
- Tratamento de erros unificado num único `ApiExceptionHandler`: toda a API responde com `{ "erro": "mensagem" }` e os erros de JSON malformado ou de identificador inválido passaram a ter uma mensagem clara.
- O cálculo dos perfis para a formação de grupos lê os dados comuns (contribuições das UCs e competências) uma única vez por geração, em vez de uma vez por estudante.
- Os pesos do matching são normalizados para somarem 1, por isso a pontuação de um grupo fica sempre entre 0 e 1.
- Novo aspeto do frontend: navegação com ícones, avatares dos estudantes, um cartão por competência no perfil e um cartão por grupo, sem alterar a lógica nem a API.

### Segurança
- Cabeçalhos de segurança em todas as respostas da API (`X-Content-Type-Options`, `X-Frame-Options`, `Content-Security-Policy`, `Cache-Control`, `Referrer-Policy`), na sequência da análise com o OWASP ZAP.

## [0.2.0] - Sprint 2

### Adicionado
- Gestão de estudantes (criar, listar, editar) com persistência.
- Histórico académico: unidades curriculares, inscrições e notas.
- Perfil do estudante por competência, com nível, confiança e origem, calculado a partir das notas.
- Cold start: questionário de auto-declaração, que perde peso à medida que surgem notas.
- Explicação do perfil ("Porquê este valor?").
- 84 testes unitários (JUnit 5 e Mockito) e build reproduzível com o Maven Wrapper.

## [0.1.0] - Sprint 1

### Adicionado
- Estrutura inicial full-stack: Spring Boot, React (Vite), PostgreSQL/H2 e Maven.
- Casos de uso, modelo de domínio, arquitetura e decisões técnicas.
- Processo de trabalho no GitHub (Issues, branches, Pull Requests e revisões).
