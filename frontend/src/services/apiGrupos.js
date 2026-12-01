// Chamadas ao backend para a formação de grupos (Sprint 3).
// Tal como em api.js, os pedidos vão para /api e o Vite encaminha-os para o backend (porta 8080).

const MENSAGEM_SEM_SERVIDOR = 'Não foi possível contactar o servidor. O backend está a correr?'

async function pedir(url, opcoes) {
  let resposta
  try {
    resposta = await fetch(url, opcoes)
  } catch {
    throw new Error(MENSAGEM_SEM_SERVIDOR)
  }

  // Com o backend desligado, o proxy do Vite responde 502/503/504 em vez de o fetch falhar
  if (resposta.status === 502 || resposta.status === 503 || resposta.status === 504) {
    throw new Error(MENSAGEM_SEM_SERVIDOR)
  }

  if (!resposta.ok) {
    // A API devolve os erros como { "erro": "mensagem" }
    const corpo = await resposta.json().catch(() => ({}))
    const erro = new Error(corpo.erro || corpo.mensagem || 'Pedido falhou (código ' + resposta.status + ')')
    erro.estado = resposta.status // 400, 404, 422...
    throw erro
  }

  return resposta.json()
}

function enviarJson(metodo, corpo) {
  return {
    method: metodo,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(corpo),
  }
}

export function criarContexto(nome, estudanteIds) {
  return pedir('/api/contextos-grupos', enviarJson('POST', { nome: nome, estudanteIds: estudanteIds }))
}

export function gerarGrupos(contextoId, pesos) {
  return pedir('/api/contextos-grupos/' + contextoId + '/geracoes', enviarJson('POST', { pesos: pesos }))
}

export function listarGeracoes(contextoId) {
  return pedir('/api/contextos-grupos/' + contextoId + '/geracoes')
}

export function obterGeracao(idGeracao) {
  return pedir('/api/geracoes/' + idGeracao)
}
