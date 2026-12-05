# Análise de segurança com o OWASP ZAP — StudyMatch (Sprint 3)

Responsável: Inês Rodrigues (Membro 1) · Issue S3-14

Secção 12.1 do enunciado. Os testes manuais estão em `TESTES_MANUAIS.md`.

---

## 1. Como foi feita

Análise feita a 4 de dezembro de 2026 com o ZAP 2.17.1, antes de qualquer correção.

1. Arrancar o backend com os dados de demonstração:
   `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2,demo"` (porta 8080).
2. Arrancar o frontend: `cd frontend`, `npm install`, `npm run dev` (porta 5173).
3. Abrir o **ZAP Desktop** e escolher **No, I do not want to persist this session**. Como o proxy do ZAP também usa a porta 8080 por defeito, foi mudado para a **8090** (Ferramentas → Opções → Network → Local Servers/Proxies), para não chocar com o backend.
4. Em **Quick Start → Automated Scan**, com a política *Dev Standard*, o *spider* tradicional ligado e o *spider* moderno desligado:
   - URL to attack: `http://localhost:8080/api/estudantes` → **Atacar**;
   - quando terminou, repetiu-se com `http://localhost:5173`.
5. No fim: **Relatório → Generate Report**, modelo *Traditional HTML Report*, com os dois sites, guardado como `seguranca/zap-relatorio-antes.html`. A pasta `seguranca/2026-12-04-ZAP-Report-localhost/` tem os estilos e o logótipo usados pelo relatório.
6. Prints: `zap-alertas-antes.png` (lista de alertas) e `zap-alertas-antes-api.png` (detalhe do alerta na API).
7. Depois da correção (5 de dezembro de 2026), repetiu-se a análise à API numa sessão nova do ZAP, com as mesmas opções. O relatório ficou em `seguranca/zap-relatorio-depois.html`, com os prints `zap-spider-depois.png`, `zap-alertas-depois.png` e `postman-depois.png`.

## 2. Resumo dos alertas

O ZAP encontrou **5 tipos de alerta**: nenhum de risco alto, 2 de risco médio, 1 de risco baixo e 2 informativos. Na API (`localhost:8080`) apareceu só um, o *X-Content-Type-Options Header Missing*. Os restantes vêm do frontend, que estava a correr no servidor de desenvolvimento do Vite.

| Alerta | Risco | Onde aparece | Relevante? |
|---|---|---|---|
| Content Security Policy (CSP) Header Not Set | Médio | 3 respostas do frontend (`localhost:5173`) | Não neste contexto: só aparece no servidor de desenvolvimento do Vite (ver secção 4) |
| Missing Anti-clickjacking Header | Médio | 3 respostas do frontend (`localhost:5173`) | Não neste contexto: só aparece no servidor de desenvolvimento do Vite (ver secção 4) |
| X-Content-Type-Options Header Missing | Baixo | 6 respostas: `GET /api/estudantes` e 5 ficheiros do frontend. O ZAP marca-o como sistémico | **Sim** — analisado na secção 3 |
| Information Disclosure - Suspicious Comments | Informativo | 1 ficheiro do Vite (`/@vite/client`) | Não (ver secção 4) |
| Modern Web Application | Informativo | 3 respostas do frontend | Não: só indica que o frontend é uma aplicação React |

## 3. Análise de um alerta relevante

Alerta escolhido: o único que aparece na API, que é a parte da aplicação que guarda e devolve os dados dos estudantes.

| Pergunta | Resposta |
|---|---|
| **Alerta e risco** | *X-Content-Type-Options Header Missing* — risco baixo, confiança média (CWE-693, WASC 15, regra passiva 10021). |
| **O que significa** | A resposta não diz ao browser para respeitar o tipo de conteúdo declarado. Sem o cabeçalho `X-Content-Type-Options: nosniff`, um browser pode tentar "adivinhar" o tipo e tratar uma resposta como HTML ou script. |
| **Componente afetado** | Todas as respostas da API (`/api/**`). O ZAP detetou-o em `GET /api/estudantes`, mas o problema está na configuração do servidor Spring Boot e não num endpoint em particular. |
| **É um problema real?** | Sim, embora de risco baixo. A API devolve dados escritos pelos utilizadores, como nomes de estudantes. No teste manual S1 (`TESTES_MANUAIS.md`) confirmou-se que um nome com `<script>` é guardado tal e qual; se um browser interpretasse essa resposta como HTML, o script podia ser executado. |
| **Ação corretiva** | Criado o filtro `CabecalhosSegurancaFiltro`, que acrescenta a todas as respostas da API `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Content-Security-Policy: default-src 'none'; frame-ancestors 'none'`, `Cache-Control: no-store` e `Referrer-Policy: no-referrer`. Assim fica também resolvida, na API, a falta de CSP e de proteção contra *clickjacking*. |
| **Verificação** | 1) Teste JUnit `CabecalhosSegurancaFiltroTest`: `mvnw clean verify` com 152 testes e 0 falhas. 2) Coleção Postman: antes falhavam os 4 testes da pasta "Segurança — cabeçalhos"; depois passam os 84 (`postman-depois.png`). 3) Nova análise com o ZAP à API: o *spider* percorreu os 3 endereços de `localhost:8080` e a análise terminou com 0 alertas (`zap-spider-depois.png`, `zap-alertas-depois.png` e `zap-relatorio-depois.html`). |

## 4. Alertas que não são problema (falsos positivos ou sem impacto)

| Alerta | Porque não é um problema real |
|---|---|
| Content Security Policy (CSP) Header Not Set e Missing Anti-clickjacking Header, no frontend (`localhost:5173`) | Aparecem nas respostas do servidor de desenvolvimento do Vite (`npm run dev`), que só serve para programar e não é usado em produção. Em produção, os ficheiros do frontend seriam servidos com os cabeçalhos definidos nesse servidor. Na API, estes cabeçalhos passam a ser enviados com a correção. |
| X-Content-Type-Options Header Missing, nos ficheiros do frontend | Mesmo motivo: são ficheiros servidos pelo servidor de desenvolvimento do Vite (`favicon.svg`, `src/main.jsx`, etc.). |
| Information Disclosure - Suspicious Comments | Aparece em `/@vite/client`, um ficheiro da própria biblioteca Vite. O ZAP assinalou a palavra "FROM" num comentário sobre *plugins*; não é código da equipa e não revela nada sobre a aplicação nem sobre a base de dados. |
| Modern Web Application | É apenas informativo: o ZAP deteta que o frontend é uma aplicação de página única (React) e sugere usar o *spider* AJAX. Não indica nenhuma vulnerabilidade. |

---

## 5. Conclusão

A análise com o ZAP não encontrou alertas de risco alto. Na API apareceu apenas a falta do cabeçalho `X-Content-Type-Options`, que é um problema real, ainda que de risco baixo, porque a API devolve texto escrito pelos utilizadores. A correção foi um filtro que acrescenta os cabeçalhos de segurança a todas as respostas da API. Depois dela, o teste JUnit passa, a coleção Postman passa nos 84 testes e uma nova análise do ZAP à API terminou sem nenhum alerta. Os restantes alertas vêm do servidor de desenvolvimento do Vite ou são apenas informativos. Fica por resolver a falta de autenticação, que não fazia parte deste sprint e está registada como limitação conhecida nas Release Notes.
