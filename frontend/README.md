# StudyMatch — Frontend

Interface web do StudyMatch, feita em **React 19** com **Vite**.

## Requisitos

- **Node.js 20.19 ou superior** (ou 22.12+), que inclui o `npm`. Confirmar com `node -v`.
- O **backend a correr** em `http://localhost:8080` (ver o `README.md` na raiz do repositório).

## Arrancar

Dentro da pasta `frontend`:

```
npm install
npm run dev
```

O `npm install` só é preciso da primeira vez (ou quando o `package.json` muda). Depois, abrir **http://localhost:5173**.

Para ter dados com que experimentar, arrancar o backend com o perfil de demonstração (23 estudantes):

```
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2,demo"
```

## Como o frontend fala com o backend

Todos os pedidos usam caminhos começados por `/api`. Em desenvolvimento, o Vite reencaminha-os para o backend (`localhost:8080`), como está configurado em `vite.config.js`. Por isso não é preciso configurar CORS nem escrever o endereço do backend no código.

## Separadores

| Separador | O que permite fazer |
|---|---|
| Estudantes | Criar, listar e editar estudantes |
| Notas | Registar inscrições e notas do estudante selecionado |
| Questionário | Auto-declaração de competências (cold start) |
| Perfil | Perfil por competência, com a explicação de cada valor |
| **Grupos** (Sprint 3) | Criar um contexto com estudantes elegíveis, ajustar os pesos do matching, gerar grupos de 4 ou 5, ver a explicação de cada grupo e abrir gerações anteriores |

## Mensagens de erro

Os erros da API aparecem numa caixa vermelha por cima do formulário, com a mensagem enviada pelo backend (`{ "erro": "..." }`). Casos tratados no separador Grupos:

- **Servidor desligado:** "Não foi possível contactar o servidor. O backend está a correr?"
- **Dados em falta** (nome do contexto ou estudantes): o aviso aparece antes de enviar o pedido.
- **Número de estudantes sem distribuição válida** (por exemplo, 6): explica que não é possível formar grupos de 4 ou 5 (erro 422).

## Outros comandos

| Comando | Para quê |
|---|---|
| `npm run build` | Gera a versão de produção na pasta `dist/` |
| `npm run preview` | Serve localmente a versão gerada pelo `build` |
| `npm run lint` | Verifica o código com o ESLint |

## Estrutura

```
src/
  App.jsx                 separadores e estudante selecionado
  services/api.js         pedidos do Sprint 2 (estudantes, notas, perfil)
  services/apiGrupos.js   pedidos da formação de grupos
  components/             um componente por ecrã (…Pagina.jsx)
  components/grupos/      peças do ecrã de grupos (cartão, lista, seletor, pesos, histórico)
```
