// Extensão da equipa: o utilizador escolhe os pesos do matching.
// Os três pesos são relativos (o backend normaliza-os para somarem 1), por isso mostra-se também
// a percentagem efetiva de cada um.
const PESOS = [
  { campo: 'pesoCobertura', titulo: 'Cobertura de competências' },
  { campo: 'pesoEquilibrio', titulo: 'Equilíbrio das médias' },
  { campo: 'pesoColdStart', titulo: 'Penalização de cold start repetido' },
]

export default function ControloPesos({ pesos, aoAlterar }) {
  function alterar(campo, texto) {
    const novo = Object.assign({}, pesos)
    novo[campo] = Number(texto)
    aoAlterar(novo)
  }

  const soma = PESOS.reduce(function (total, peso) {
    return total + pesos[peso.campo]
  }, 0)

  function efetivo(campo) {
    return soma === 0 ? 0 : Math.round((pesos[campo] / soma) * 100)
  }

  return (
    <div className="sm-caixa">
      <h3>Pesos do matching</h3>

      {PESOS.map(function (peso) {
        return (
          <div key={peso.campo} className="sm-linha-peso">
            <label>
              <span>
                {peso.titulo}
              </span>
              <span className="sm-valor">
                <strong>{pesos[peso.campo].toFixed(2)}</strong> · efetivo {efetivo(peso.campo)}%
              </span>
              <input
                type="range"
                min="0"
                max="1"
                step="0.05"
                value={pesos[peso.campo]}
                onChange={function (evento) {
                  alterar(peso.campo, evento.target.value)
                }}
              />
            </label>
          </div>
        )
      })}

      {soma === 0 && <p className="erro">Pelo menos um dos pesos tem de ser maior do que 0.</p>}

      <div className="sm-linha-peso sm-limiar">
        <label>
          <span>Nível mínimo para contar como competência</span>
          <span className="sm-valor">
            <strong>{pesos.limiarCompetencia.toFixed(2)}</strong>
          </span>
          <input
            type="range"
            min="0"
            max="1"
            step="0.05"
            value={pesos.limiarCompetencia}
            onChange={function (evento) {
              alterar('limiarCompetencia', evento.target.value)
            }}
          />
        </label>
      </div>
    </div>
  )
}
