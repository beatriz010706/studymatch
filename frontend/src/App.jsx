import { useEffect, useState } from 'react'
import { listarEstudantes, obterEstado } from './services/api.js'
import EstudantesPagina from './components/EstudantesPagina.jsx'
import InscricoesPagina from './components/InscricoesPagina.jsx'
import QuestionarioPagina from './components/QuestionarioPagina.jsx'
import PerfilPagina from './components/PerfilPagina.jsx'
import GruposPagina from './components/GruposPagina.jsx'
import Avatar from './components/comum/Avatar.jsx'
import Icone from './components/comum/Icone.jsx'

const SEPARADORES = [
  { id: 'estudantes', titulo: 'Estudantes', descricao: 'Registar, editar e escolher estudantes' },
  { id: 'notas', titulo: 'Notas', descricao: 'Inscrições e notas do estudante selecionado' },
  { id: 'questionario', titulo: 'Questionário', descricao: 'Auto-declaração de competências (cold start)' },
  { id: 'perfil', titulo: 'Perfil', descricao: 'Nível e confiança por competência, com explicação' },
  { id: 'grupos', titulo: 'Grupos', descricao: 'Formação automática de grupos de 4 ou 5 estudantes' },
]

function App() {
  const [estado, setEstado] = useState(null)
  const [estudantes, setEstudantes] = useState([])
  const [idSelecionado, setIdSelecionado] = useState('')
  const [separador, setSeparador] = useState('estudantes')
  const [erro, setErro] = useState('')

  async function carregarEstudantes() {
    try {
      setErro('')
      setEstado(await obterEstado())
      setEstudantes(await listarEstudantes())
    } catch (excecao) {
      setEstado(null)
      setErro(excecao.message)
    }
  }

  useEffect(() => {
    carregarEstudantes()
  }, [])

  // O estudante selecionado é partilhado por todos os separadores
  const estudanteSelecionado = estudantes.find((estudante) => String(estudante.id) === String(idSelecionado))

  function renderizarSeparador() {
    if (separador === 'estudantes') {
      return (
        <EstudantesPagina
          estudantes={estudantes}
          aoAlterar={carregarEstudantes}
          aoSelecionar={(id) => setIdSelecionado(String(id))}
        />
      )
    }

    // A formação de grupos trabalha com vários estudantes: não precisa de um estudante selecionado
    if (separador === 'grupos') {
      return <GruposPagina estudantes={estudantes} />
    }

    if (!estudanteSelecionado) {
      return (
        <div className="vazio">
          <Icone nome="perfil" tamanho={40} />
          <p>Escolha um estudante na barra de cima para continuar.</p>
        </div>
      )
    }

    if (separador === 'notas') {
      return <InscricoesPagina estudante={estudanteSelecionado} />
    }
    if (separador === 'questionario') {
      return <QuestionarioPagina estudante={estudanteSelecionado} aoGuardar={() => setSeparador('perfil')} />
    }
    if (separador === 'perfil') {
      return <PerfilPagina estudante={estudanteSelecionado} />
    }
    return null
  }

  const separadorAtual = SEPARADORES.find((item) => item.id === separador)

  return (
    <div className="aplicacao">
      <header className="barra-topo">
        <div className="barra-interior">
          <div className="marca">
            <div className="logotipo">SM</div>
            <strong>StudyMatch</strong>
          </div>

          <nav>
            {SEPARADORES.map((item) => (
              <button
                key={item.id}
                className={item.id === separador ? 'ativo' : ''}
                onClick={() => setSeparador(item.id)}
              >
                <Icone nome={item.id} tamanho={16} />
                {item.titulo}
              </button>
            ))}
          </nav>

          <div className="seletor">
            {estudanteSelecionado && <Avatar nome={estudanteSelecionado.nome} tamanho={30} />}
            <select
              id="estudante"
              aria-label="Estudante selecionado"
              value={idSelecionado}
              onChange={(evento) => setIdSelecionado(evento.target.value)}
            >
              <option value="">-- escolher estudante --</option>
              {estudantes.map((estudante) => (
                <option key={estudante.id} value={estudante.id}>
                  {estudante.numeroAluno} - {estudante.nome}
                </option>
              ))}
            </select>
          </div>
        </div>
      </header>

      <main>
        <div className="titulo-pagina">
          <div>
            <h1>{separadorAtual.titulo}</h1>
            <p>{separadorAtual.descricao}</p>
          </div>
          {estado ? (
            <span className="estado ligado">Backend ligado · {estado.totalEstudantes} estudantes</span>
          ) : (
            <span className="estado desligado">Backend indisponível</span>
          )}
        </div>
        {erro && <p className="erro">{erro}</p>}
        <section>{renderizarSeparador()}</section>
      </main>
    </div>
  )
}

export default App
