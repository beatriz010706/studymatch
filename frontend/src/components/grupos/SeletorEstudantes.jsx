// Lista de estudantes com caixas de seleção. O estado fica na página (props).
export default function SeletorEstudantes({ estudantes, selecionados, aoAlterar }) {
  function alternar(id) {
    if (selecionados.includes(id)) {
      aoAlterar(
        selecionados.filter(function (outro) {
          return outro !== id
        }),
      )
    } else {
      aoAlterar(selecionados.concat([id]))
    }
  }

  function selecionarTodos() {
    aoAlterar(
      estudantes.map(function (estudante) {
        return estudante.id
      }),
    )
  }

  function limpar() {
    aoAlterar([])
  }

  return (
    <div className="sm-caixa">
      <div className="sm-caixa-topo">
        <h3>
          Estudantes elegíveis <span className="sm-contador">{selecionados.length}</span>
        </h3>
        <div className="sm-botoes">
          <button type="button" onClick={selecionarTodos}>
            Selecionar todos
          </button>
          <button type="button" onClick={limpar}>
            Limpar
          </button>
        </div>
      </div>
      <ul className="sm-lista-estudantes">
        {estudantes.map(function (estudante) {
          const escolhido = selecionados.includes(estudante.id)
          return (
            <li key={estudante.id}>
              <label className={escolhido ? 'escolhido' : ''}>
                <input
                  type="checkbox"
                  checked={escolhido}
                  onChange={function () {
                    alternar(estudante.id)
                  }}
                />
                <span>
                  {estudante.nome}
                  <small>{estudante.numeroAluno}</small>
                </span>
              </label>
            </li>
          )
        })}
      </ul>
    </div>
  )
}
