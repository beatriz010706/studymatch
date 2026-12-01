// Chamadas ao backend para a formação de grupos (Sprint 3).
// Tal como em api.js, os pedidos vão para /api e o Vite encaminha-os para o backend (porta 8080).

async function pedir(url, opcoes) {
  const resposta = await fetch(url, opcoes)
  if (!resposta.ok) {
    const corpo = await resposta.json().catch(() => ({}))
    throw new Error(corpo.erro || corpo.mensagem || 'Pedido falhou (código ' + resposta.status + ')')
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
