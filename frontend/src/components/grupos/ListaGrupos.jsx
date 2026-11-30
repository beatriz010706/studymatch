import CartaoGrupo from './CartaoGrupo.jsx'

export default function ListaGrupos({ geracao }) {
  if (!geracao) {
    return null
  }
  return (
    <section>
      <h2>Grupos gerados</h2>
      <p>
        Geração n.º {geracao.idGeracao} em {new Date(geracao.dataGeracao).toLocaleString('pt-PT')} | Pontuação
        global: {geracao.pontuacaoGlobal.toFixed(3)} | Semente: {geracao.semente}
      </p>
      <div className="sm-grelha-grupos">
        {geracao.grupos.map(function (grupo) {
          return <CartaoGrupo key={grupo.numero} grupo={grupo} />
        })}
      </div>
    </section>
  )
}
