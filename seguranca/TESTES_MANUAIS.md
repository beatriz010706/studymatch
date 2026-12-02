# Testes manuais de segurança da API — StudyMatch (Sprint 3)

Responsável: Inês Rodrigues (Membro 1) · Issue S3-13

Secção 12.2 do enunciado. A análise automática com o OWASP ZAP está em `ANALISE_ZAP.md`.

---

Executados com a pasta **"Segurança — teste manual"** da coleção Postman (`postman/StudyMatch.postman_collection.json`). Depois de correr a coleção, preencher a coluna **Observado** com o que aconteceu de facto.

Critério geral: a API nunca pode responder com erro 500 nem mostrar detalhes internos (nomes de classes, *stack traces*).

| N.º | Teste | Comportamento esperado | Observado | Conclusão |
|---|---|---|---|---|
| S1 | Criar um estudante com o nome `<script>alert(1)</script>` | 201; o texto é guardado tal e qual e devolvido como JSON. No frontend aparece como texto, porque o React escapa o conteúdo | 201; o nome foi guardado e devolvido como texto simples, em JSON | Conforme |
| S2 | `GET /api/geracoes/abc` | 400, sem detalhes internos | 400; a resposta não mostra *stack trace* nem nomes de classes | Conforme |
| S3 | `GET /api/estudantes/1 OR 1=1` (tentativa de injeção SQL) | 400; o id é convertido para número antes de chegar à base de dados, por isso a injeção não é possível | 400; o pedido foi rejeitado antes de chegar à base de dados, sem detalhes internos | Conforme |
| S4 | `POST /api/contextos-grupos` com JSON malformado | 400, sem detalhes internos | 400; sem detalhes internos | Conforme |
| S5 | `GET /api/geracoes/-1` | 404 | 404; sem detalhes internos | Conforme |
| S6 | Nome de contexto com 10 000 caracteres | 400 (limite de 120 caracteres) | 400; o corpo da resposta traz a mensagem de erro | Conforme |
| S7 | `"anoCurricular": "dois"` ao criar um estudante | 400, sem detalhes internos | 400; sem detalhes internos | Conforme |

### Observações

- **Autenticação:** a API não tem autenticação nem perfis de utilizador, por isso qualquer cliente que conheça um id consegue ler qualquer geração ou estudante. Não foi corrigido neste sprint e fica registado como **limitação conhecida** nas Release Notes.
- **Injeção SQL:** o acesso à base de dados é feito com Spring Data JPA, com consultas parametrizadas, e não há SQL construído com texto do utilizador.

## Conclusão

Os sete testes tiveram o resultado esperado. A API rejeitou todos os pedidos inválidos com 400 ou 404, nunca respondeu com erro 500 e nenhuma resposta mostrou *stack traces* ou nomes de classes. O texto com `<script>` foi guardado como texto simples, e a tentativa de injeção SQL foi travada logo na conversão do id. A falta de autenticação continua a ser a principal limitação e fica registada nas Release Notes.

### Evidências

Execução da coleção no Postman a 2 de dezembro de 2026 (ambiente *StudyMatch local*, backend com os perfis `h2,demo`). Os S1 a S7 passaram todos (14 asserções).

![S1 a S3](postman-teste-manual-1.png)

![S4 a S6](postman-teste-manual-2.png)

![S7](postman-teste-manual-3.png)
