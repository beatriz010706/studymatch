import CartaoGrupo from './CartaoGrupo.jsx'

export default function ListaGrupos({ geracao }) {
  if (!geracao) {
    return null
  }
  const totalEstudantes = geracao.grupos.reduce(function (total, grupo) {
    return total + grupo.membros.length
  }, 0)
  const totalColdStart = geracao.grupos.reduce(function (total, grupo) {
    return total + grupo.numeroColdStart
  }, 0)

  return (
    <div className="sm-resultado">
      <div className="sm-resultado-topo">
        <h2>Grupos gerados</h2>
        <span className="sm-detalhe">
          Geração n.º {geracao.idGeracao} · {new Date(geracao.dataGeracao).toLocaleString('pt-PT')} · semente{' '}
          {geracao.semente}
        </span>
      </div>

      <div className="indicadores">
        <div className="indicador destaque">
          <span>Pontuação global</span>
          <strong>{geracao.pontuacaoGlobal.toFixed(2)}</strong>
        </div>
        <div className="indicador">
          <span>Grupos</span>
          <strong>{geracao.grupos.length}</strong>
        </div>
        <div className="indicador">
          <span>Estudantes</span>
          <strong>{totalEstudantes}</strong>
        </div>
        <div className="indicador">
          <span>Em cold start</span>
          <strong>{totalColdStart}</strong>
        </div>
      </div>

      <div className="sm-grelha-grupos">
        {geracao.grupos.map(function (grupo) {
          return <CartaoGrupo key={grupo.numero} grupo={grupo} />
        })}
      </div>
    </div>
  )
}
