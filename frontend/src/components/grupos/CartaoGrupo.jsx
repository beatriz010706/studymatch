function percentagem(valor) {
  return Math.round(valor * 100) + '%'
}

// Mostra UM grupo: membros, dados do perfil e a explicação.
// Nota de segurança: o React escapa o texto automaticamente. Não usar dangerouslySetInnerHTML.
export default function CartaoGrupo({ grupo }) {
  return (
    <div className="sm-cartao-grupo">
      <h3>
        Grupo {grupo.numero} ({grupo.membros.length} estudantes)
      </h3>
      <p className="sm-explicacao">{grupo.explicacao}</p>
      <ul className="sm-indicadores">
        <li>Pontuação: {grupo.pontuacao.toFixed(3)}</li>
        <li>Média do grupo: {grupo.mediaDoGrupo.toFixed(2)}</li>
        <li>Cobertura de competências: {percentagem(grupo.cobertura)}</li>
        <li>Estudantes cold start: {grupo.numeroColdStart}</li>
      </ul>
      <table>
        <thead>
          <tr>
            <th>Nome</th>
            <th>Média</th>
            <th>Competências</th>
            <th>Cold start</th>
          </tr>
        </thead>
        <tbody>
          {grupo.membros.map(function (membro) {
            return (
              <tr key={membro.id}>
                <td>{membro.nome}</td>
                <td>{membro.media.toFixed(2)}</td>
                <td>{membro.competencias}</td>
                <td>{membro.coldStart ? 'Sim' : 'Não'}</td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}
