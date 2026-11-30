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
      <h3>Estudantes elegíveis ({selecionados.length} selecionados)</h3>
      <div className="sm-botoes">
        <button type="button" onClick={selecionarTodos}>
          Selecionar todos
        </button>
        <button type="button" onClick={limpar}>
          Limpar
        </button>
      </div>
      <ul className="sm-lista-estudantes">
        {estudantes.map(function (estudante) {
          return (
            <li key={estudante.id}>
              <label>
                <input
                  type="checkbox"
                  checked={selecionados.includes(estudante.id)}
                  onChange={function () {
                    alternar(estudante.id)
                  }}
                />{' '}
                {estudante.numeroAluno} - {estudante.nome}
              </label>
            </li>
          )
        })}
      </ul>
    </div>
  )
}
