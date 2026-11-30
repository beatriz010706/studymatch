import { useState } from 'react'
import { criarContexto, gerarGrupos } from '../services/apiGrupos.js'
import SeletorEstudantes from './grupos/SeletorEstudantes.jsx'
import ControloPesos from './grupos/ControloPesos.jsx'
import ListaGrupos from './grupos/ListaGrupos.jsx'
import './grupos/grupos.css'

// Valores iguais aos pesos padrão do backend (PesosMatching.padrao)
const PESOS_INICIAIS = {
  pesoCobertura: 0.5,
  pesoEquilibrio: 0.3,
  pesoColdStart: 0.2,
  limiarCompetencia: 0.6,
}

// Separador "Grupos": criar um contexto e gerar grupos.
export default function GruposPagina({ estudantes }) {
  const [selecionados, setSelecionados] = useState([])
  const [nomeContexto, setNomeContexto] = useState('')
  const [pesos, setPesos] = useState(PESOS_INICIAIS)
  const [contexto, setContexto] = useState(null)
  const [geracaoAtual, setGeracaoAtual] = useState(null)
  const [mensagemErro, setMensagemErro] = useState('')

  async function aoCriarContexto() {
    setMensagemErro('')
    try {
      setContexto(await criarContexto(nomeContexto, selecionados))
      setGeracaoAtual(null)
    } catch (erro) {
      setMensagemErro(erro.message)
    }
  }

  async function aoGerar() {
    setMensagemErro('')
    try {
      setGeracaoAtual(await gerarGrupos(contexto.id, pesos))
    } catch (erro) {
      setMensagemErro(erro.message)
    }
  }

  return (
    <div>
      <h2>Formação automática de grupos</h2>

      {mensagemErro && <p className="erro">{mensagemErro}</p>}

      <h3>1. Criar contexto</h3>
      <label>
        Nome do contexto:{' '}
        <input
          type="text"
          value={nomeContexto}
          maxLength={120}
          onChange={(evento) => setNomeContexto(evento.target.value)}
        />
      </label>
      <SeletorEstudantes estudantes={estudantes} selecionados={selecionados} aoAlterar={setSelecionados} />
      <button type="button" onClick={aoCriarContexto}>
        Criar contexto
      </button>
      {contexto && (
        <p className="ok">
          Contexto «{contexto.nome}» criado (n.º {contexto.id}) com {contexto.estudanteIds.length} estudantes.
        </p>
      )}

      {contexto && (
        <>
          <h3>2. Gerar grupos</h3>
          <ControloPesos pesos={pesos} aoAlterar={setPesos} />
          <button type="button" onClick={aoGerar}>
            Gerar grupos
          </button>
        </>
      )}

      <ListaGrupos geracao={geracaoAtual} />
    </div>
  )
}
