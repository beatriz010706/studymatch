// Círculo com as iniciais do estudante. A cor depende do nome, por isso é sempre a mesma para a mesma pessoa.
const CORES = ['#2f5bd3', '#0f766e', '#7c3aed', '#c2410c', '#be185d', '#0369a1', '#4d7c0f', '#b45309']

function iniciais(nome) {
  const partes = (nome || '?').trim().split(/\s+/)
  const primeira = partes[0].charAt(0)
  const ultima = partes.length > 1 ? partes[partes.length - 1].charAt(0) : ''
  return (primeira + ultima).toUpperCase()
}

function corDe(nome) {
  let soma = 0
  for (const letra of nome || '') {
    soma = soma + letra.charCodeAt(0)
  }
  return CORES[soma % CORES.length]
}

export default function Avatar({ nome, tamanho = 32 }) {
  return (
    <span
      className="avatar"
      style={{ width: tamanho, height: tamanho, fontSize: tamanho * 0.38, background: corDe(nome) }}
      aria-hidden="true"
    >
      {iniciais(nome)}
    </span>
  )
}
