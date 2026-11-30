// Extensão da equipa: o utilizador escolhe os pesos do matching.
export default function ControloPesos({ pesos, aoAlterar }) {
  function alterar(campo, texto) {
    const novo = Object.assign({}, pesos)
    novo[campo] = Number(texto)
    aoAlterar(novo)
  }

  function linha(campo, titulo) {
    return (
      <div className="sm-linha-peso">
        <label>
          {titulo}: <strong>{pesos[campo].toFixed(2)}</strong>
          <input
            type="range"
            min="0"
            max="1"
            step="0.05"
            value={pesos[campo]}
            onChange={function (evento) {
              alterar(campo, evento.target.value)
            }}
          />
        </label>
      </div>
    )
  }

  return (
    <div className="sm-caixa">
      <h3>Pesos do matching</h3>
      {linha('pesoCobertura', 'Cobertura de competências')}
      {linha('pesoEquilibrio', 'Equilíbrio das médias')}
      {linha('pesoColdStart', 'Penalização de cold start repetido')}
      {linha('limiarCompetencia', 'Nível mínimo para contar como competência')}
    </div>
  )
}
