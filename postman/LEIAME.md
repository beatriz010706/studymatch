# Testes de integração com Postman

Coleção: `StudyMatch.postman_collection.json` · Ambiente: `ambiente_local.postman_environment.json` (`baseUrl = http://localhost:8080`).

## Pré-condição

O backend tem de estar a correr **com os dados de demonstração** (23 estudantes). A opção mais limpa para testes é a base de dados em memória, que começa vazia em cada arranque:

```
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2,demo"
```

## Correr no Postman

1. **Import** → escolher os dois ficheiros desta pasta.
2. No canto de cima à direita, escolher o ambiente **StudyMatch local**.
3. Clicar com o botão direito na coleção → **Run collection** → **Run StudyMatch — Sprint 3**.
4. Tirar um print do resultado (número de testes que passaram e falharam).

As pastas correm por ordem e passam variáveis entre si (ids de estudantes, contexto e geração). Por isso, corre a coleção inteira e não pastas soltas.

## Correr no terminal (Newman)

Precisa de Node.js. Na raiz do repositório:

```
.\postman\executar_newman.ps1
```

O resultado fica também em `postman/resultados/newman.xml`.

## O que cada pasta testa (secção 7.1 do enunciado)

| Pasta | Teste do enunciado | O que verifica |
|---|---|---|
| Teste 1 — Operação válida | Teste 1 | Estado da API, criar estudante (201 e dados devolvidos), ler perfil |
| Teste 2 — Operação inválida | Teste 2 | Campos em falta, ano inválido, nota 25, id inexistente (404), contexto vazio, repetido ou com estudante inexistente |
| Teste 3 — Persistência | Teste 3 | Criar estudante e nota, voltar a ler e comparar com o que foi enviado |
| Teste 4 — Fluxo completo | Teste 4 | Estudante com notas → perfil → estudante em cold start → questionário → perfil → contexto → gerar grupos → consultar geração → histórico (14 pedidos ligados por variáveis) |
| Teste 5 — Geração de grupos | Teste 5 | Gerar grupos, grupos com estudantes e explicação, consulta posterior, pesos configurados, peso negativo (400), 6 estudantes (422), geração inexistente (404) |
| Segurança — teste manual | Secção 12.2 | Script no nome, id não numérico, tentativa de injeção SQL, JSON malformado, id negativo, nome gigante, tipo errado |
| Segurança — cabeçalhos | Secção 12.1 (verificação) | Cabeçalhos de segurança; **só passa depois da correção do ZAP** |
