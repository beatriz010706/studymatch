// Lista de gerações anteriores do contexto; clicar abre uma delas.
export default function HistoricoGeracoes({ geracoes, aoAbrir }) {
  if (!geracoes || geracoes.length === 0) {
    return <p className="aviso">Ainda não existem gerações para este contexto.</p>
  }
  return (
    <div className="sm-caixa">
      <h3>Histórico de gerações</h3>
      <table className="sm-historico">
        <thead>
          <tr>
            <th>Geração</th>
            <th>Data</th>
            <th>Grupos</th>
            <th>Pontuação</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {geracoes.map(function (geracao) {
            return (
              <tr key={geracao.idGeracao}>
                <td>n.º {geracao.idGeracao}</td>
                <td>{new Date(geracao.dataGeracao).toLocaleString('pt-PT')}</td>
                <td>{geracao.numeroGrupos}</td>
                <td>{geracao.pontuacaoGlobal.toFixed(2)}</td>
                <td>
                  <button
                    type="button"
                    className="secundario"
                    onClick={function () {
                      aoAbrir(geracao.idGeracao)
                    }}
                  >
                    Ver
                  </button>
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}
