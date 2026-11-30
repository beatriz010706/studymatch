// Lista de gerações anteriores do contexto; clicar abre uma delas.
export default function HistoricoGeracoes({ geracoes, aoAbrir }) {
  if (!geracoes || geracoes.length === 0) {
    return <p>Ainda não existem gerações para este contexto.</p>
  }
  return (
    <div className="sm-caixa">
      <h3>Histórico de gerações</h3>
      <ul className="sm-historico">
        {geracoes.map(function (geracao) {
          return (
            <li key={geracao.idGeracao}>
              <button
                type="button"
                onClick={function () {
                  aoAbrir(geracao.idGeracao)
                }}
              >
                Geração {geracao.idGeracao}
              </button>{' '}
              {new Date(geracao.dataGeracao).toLocaleString('pt-PT')} — {geracao.numeroGrupos} grupos,
              pontuação {geracao.pontuacaoGlobal.toFixed(3)}
            </li>
          )
        })}
      </ul>
    </div>
  )
}
