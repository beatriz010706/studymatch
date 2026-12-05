import Avatar from '../comum/Avatar.jsx'

const CORES_GRUPO = ['#2f5bd3', '#0f766e', '#7c3aed', '#c2410c', '#be185d', '#0369a1', '#4d7c0f', '#b45309']

function percentagem(valor) {
  return Math.round(valor * 100) + '%'
}

// Mostra UM grupo: pontuação, indicadores, explicação e membros.
// Nota de segurança: o React escapa o texto automaticamente. Não usar dangerouslySetInnerHTML.
export default function CartaoGrupo({ grupo }) {
  const cor = CORES_GRUPO[(grupo.numero - 1) % CORES_GRUPO.length]

  return (
    <div className="sm-cartao-grupo" style={{ '--cor-grupo': cor }}>
      <div className="sm-cartao-topo">
        <span className="sm-numero-grupo">Grupo {grupo.numero}</span>
        <span className="sm-pontuacao" title="Pontuação do grupo (0 a 1)">
          {grupo.pontuacao.toFixed(2)}
        </span>
      </div>

      <ul className="sm-indicadores">
        <li>
          Cobertura
          <strong>{percentagem(grupo.cobertura)}</strong>
        </li>
        <li>
          Média
          <strong>{grupo.mediaDoGrupo.toFixed(2)}</strong>
        </li>
        <li>
          Cold start
          <strong>{grupo.numeroColdStart}</strong>
        </li>
      </ul>

      <p className="sm-explicacao">{grupo.explicacao}</p>

      <ul className="sm-membros">
        {grupo.membros.map(function (membro) {
          return (
            <li key={membro.id}>
              <Avatar nome={membro.nome} tamanho={26} />
              <div>
                <strong>{membro.nome}</strong>
                <small>média {membro.media.toFixed(2)}</small>
              </div>
              {membro.coldStart && <span className="sm-cold-start">cold start</span>}
            </li>
          )
        })}
      </ul>
    </div>
  )
}
